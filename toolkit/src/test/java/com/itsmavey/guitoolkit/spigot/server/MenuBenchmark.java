package com.itsmavey.guitoolkit.spigot.server;

import com.itsmavey.guitoolkit.Menu;
import com.itsmavey.guitoolkit.MenuView;
import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.state.MutableState;
import com.itsmavey.guitoolkit.state.State;
import com.sun.management.ThreadMXBean;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.Test;

import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.Supplier;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Times menus next to chests written directly against Bukkit. Runs only when named: see docs/performance.md.
 */
public class MenuBenchmark extends ServerTest {

    private static final int ROWS = 6;
    private static final int SLOTS = 54;
    private static final int LIST = 45;
    private static final int CHANGING = 22;
    private static final int VIEWERS = 50;
    private static final int REPEATS = 8;
    private static final int WARM_UP_ROUNDS = 20;
    private static final int ROUNDS = 10;
    private static final int TURNS = 250;

    private final ThreadMXBean threads = (ThreadMXBean) ManagementFactory.getThreadMXBean();
    private final List<String> report = new ArrayList<>(Arrays.asList(
            "| Work | Way | Time | Memory |", "|---|---|---:|---:|"));

    @Test
    public void measure() throws IOException {
        compare("Open and close a menu of 54 items", ways -> {
            ways.put("By hand", this::openByHand);
            ways.put("GUIToolkit", this::openWithToolkit);
        });
        compare("Change 1 of 54 items", ways -> {
            ways.put("By hand, only that slot", this::changeByHand);
            ways.put("By hand, redrawing all", this::redrawByHand);
            ways.put("GUIToolkit", this::changeWithToolkit);
        });
        compare("Turn a page of 45 items", ways -> {
            ways.put("By hand", this::turnByHand);
            ways.put("GUIToolkit", this::turnWithToolkit);
        });
        compare("Click a button", ways -> {
            ways.put("By hand", this::clickByHand);
            ways.put("GUIToolkit", this::clickWithToolkit);
        });
        compare("A tick in which nothing changes", ways -> {
            ways.put("By hand", this::waitByHand);
            ways.put("GUIToolkit", this::waitWithToolkit);
        });
        compare("Change 1 item for 50 viewers", ways -> {
            ways.put("By hand, one inventory for all", this::shareByHand);
            ways.put("By hand, an inventory for each", this::changeEachByHand);
            ways.put("GUIToolkit, a view for each", this::shareWithToolkit);
        });
        Files.write(Paths.get("target", "benchmark.md"), report);
        System.out.println(String.join("\n", report));
    }

    private IntConsumer openByHand() {
        return turn -> {
            HandMadeMenu chest = new HandMadeMenu(ROWS, "Shop");
            for (int slot = 0; slot < SLOTS; slot++) {
                chest.set(slot, stack(slot, turn));
            }
            chest.open(alex.bukkit());
            server.ticks(1);
            alex.bukkit().closeInventory();
            server.ticks(1);
        };
    }

    private IntConsumer openWithToolkit() {
        return turn -> {
            menus.open(alex.bukkit(), Menu.chest(ROWS, "Shop", view -> {
                for (int slot = 0; slot < SLOTS; slot++) {
                    view.item(slot % 9, slot / 9, item(slot, turn));
                }
            }));
            server.ticks(1);
            assertTrue(menus.viewOf(alex.bukkit()).isPresent());
            alex.bukkit().closeInventory();
            server.ticks(1);
        };
    }

    private IntConsumer changeByHand() {
        HandMadeMenu chest = filledChest();
        chest.open(alex.bukkit());
        return turn -> {
            chest.set(CHANGING, stack(CHANGING, turn));
            server.ticks(1);
        };
    }

    private IntConsumer redrawByHand() {
        HandMadeMenu chest = filledChest();
        chest.open(alex.bukkit());
        return turn -> {
            chest.redraw(empty -> {
                for (int slot = 0; slot < SLOTS; slot++) {
                    empty.set(slot, stack(slot, slot == CHANGING ? turn : 0));
                }
            });
            server.ticks(1);
        };
    }

    private IntConsumer changeWithToolkit() {
        MutableState<Integer> state = State.of(0);
        open(menuReading(state));
        return turn -> {
            state.set(turn);
            server.ticks(1);
        };
    }

    private IntConsumer turnByHand() {
        HandMadeMenu chest = filledChest();
        chest.open(alex.bukkit());
        return turn -> {
            for (int slot = 0; slot < LIST; slot++) {
                chest.set(slot, stack(slot, turn));
            }
            server.ticks(1);
        };
    }

    private IntConsumer turnWithToolkit() {
        List<Integer> numbers = new ArrayList<>();
        for (int number = 0; number < LIST; number++) {
            numbers.add(number);
        }
        MutableState<Integer> turns = State.of(0);
        open(Menu.chest(ROWS, "Shop", view -> {
            view.layout(".........", ".........", ".........", ".........", ".........", "         ");
            view.pages('.', numbers, number -> item(number, turns.get()), (player, number) -> { });
        }));
        return turn -> {
            turns.set(turn);
            server.ticks(1);
        };
    }

    private IntConsumer clickByHand() {
        int[] clicks = {0};
        HandMadeMenu chest = filledChest().listen(server.plugin());
        chest.button(CHANGING, () -> clicks[0]++);
        chest.open(alex.bukkit());
        return clicking(clicks);
    }

    private IntConsumer clickWithToolkit() {
        int[] clicks = {0};
        open(Menu.chest(ROWS, "Shop", view -> {
            for (int slot = 0; slot < SLOTS; slot++) {
                view.button(slot % 9, slot / 9, item(slot, 0), player -> clicks[0]++);
            }
        }));
        return clicking(clicks);
    }

    private IntConsumer clicking(int[] clicks) {
        Runnable click = client.directClick(CHANGING);
        return turn -> {
            int before = clicks[0];
            click.run();
            server.ticks(1);
            assertEquals(before + 1, clicks[0]);
        };
    }

    private IntConsumer waitByHand() {
        filledChest().open(alex.bukkit());
        return turn -> server.ticks(1);
    }

    private IntConsumer waitWithToolkit() {
        open(menuReading(State.of(0)));
        return turn -> server.ticks(1);
    }

    private IntConsumer shareByHand() {
        HandMadeMenu chest = filledChest();
        viewers().forEach(viewer -> chest.open(viewer.bukkit()));
        return turn -> {
            chest.set(CHANGING, stack(CHANGING, turn));
            server.ticks(1);
        };
    }

    private IntConsumer changeEachByHand() {
        List<HandMadeMenu> chests = new ArrayList<>();
        for (RealPlayer viewer : viewers()) {
            HandMadeMenu chest = filledChest();
            chest.open(viewer.bukkit());
            chests.add(chest);
        }
        return turn -> {
            chests.forEach(chest -> chest.set(CHANGING, stack(CHANGING, turn)));
            server.ticks(1);
        };
    }

    private IntConsumer shareWithToolkit() {
        MutableState<Integer> state = State.of(0);
        Menu menu = menuReading(state);
        viewers().forEach(viewer -> menus.open(viewer.bukkit(), menu));
        server.ticks(2);
        assertEquals(VIEWERS, menus.viewsOf(menu).size());
        return turn -> {
            state.set(turn);
            server.ticks(1);
        };
    }

    private List<RealPlayer> viewers() {
        List<RealPlayer> viewers = new ArrayList<>();
        viewers.add(alex);
        while (viewers.size() < VIEWERS) {
            viewers.add(server.join("Viewer" + viewers.size()));
        }
        return viewers;
    }

    private static Menu menuReading(State<Integer> state) {
        return Menu.chest(ROWS, "Shop", view -> {
            for (int slot = 0; slot < SLOTS; slot++) {
                place(view, slot, state);
            }
        });
    }

    private static void place(MenuView view, int slot, State<Integer> state) {
        if (slot == CHANGING) {
            view.item(slot % 9, slot / 9, () -> item(slot, state.get()));
        } else {
            view.item(slot % 9, slot / 9, item(slot, 0));
        }
    }

    private static HandMadeMenu filledChest() {
        HandMadeMenu chest = new HandMadeMenu(ROWS, "Shop");
        for (int slot = 0; slot < SLOTS; slot++) {
            chest.set(slot, stack(slot, 0));
        }
        return chest;
    }

    private static ItemStack stack(int number, int turn) {
        return HandMadeMenu.stack(Material.PAPER, 1 + turn % 2, "&aOffer " + number, "&7Costs " + turn + " coins", "&eClick to buy");
    }

    private static Item item(int number, int turn) {
        return Item.of(Material.PAPER, "&aOffer " + number, "&7Costs " + turn + " coins", "&eClick to buy").amount(1 + turn % 2);
    }

    /**
     * Takes turns between the ways, so that a busy moment of the machine reaches all of them.
     */
    private void compare(String work, Consumer<Map<String, Supplier<IntConsumer>>> choices) {
        Map<String, Supplier<IntConsumer>> ways = new LinkedHashMap<>();
        choices.accept(ways);
        Map<String, Samples> samples = new LinkedHashMap<>();
        for (int repeat = 0; repeat < REPEATS; repeat++) {
            ways.forEach((way, start) -> {
                startAgain();
                sample(start.get(), samples.computeIfAbsent(way, key -> new Samples()));
            });
        }
        samples.forEach((way, taken) -> report.add(String.format(Locale.ROOT, "| %s | %s | %.1f µs | %.1f kB |",
                work, way, median(taken.nanos) / 1_000.0, median(taken.bytes) / 1_000.0)));
    }

    private void startAgain() {
        menus.shutdown();
        nothingWasLogged();
        startTheToolkit();
    }

    private void sample(IntConsumer work, Samples samples) {
        for (int round = 0; round < WARM_UP_ROUNDS; round++) {
            run(work, round);
        }
        long thread = Thread.currentThread().getId();
        for (int round = 0; round < ROUNDS; round++) {
            long allocated = threads.getThreadAllocatedBytes(thread);
            long started = System.nanoTime();
            run(work, WARM_UP_ROUNDS + round);
            samples.nanos.add((System.nanoTime() - started) / TURNS);
            samples.bytes.add((threads.getThreadAllocatedBytes(thread) - allocated) / TURNS);
        }
    }

    private void run(IntConsumer work, int round) {
        for (int turn = 1; turn <= TURNS; turn++) {
            work.accept(round * TURNS + turn);
        }
        server.discardPackets();
    }

    private static long median(List<Long> values) {
        return values.stream().sorted().skip(values.size() / 2).findFirst().orElseThrow(AssertionError::new);
    }

    private static final class Samples {

        private final List<Long> nanos = new ArrayList<>();
        private final List<Long> bytes = new ArrayList<>();
    }
}
