package com.itsmavey.guitoolkit;

import com.itsmavey.guitoolkit.item.Item;
import com.itsmavey.guitoolkit.platform.WindowType;
import com.itsmavey.guitoolkit.state.MutableState;
import com.itsmavey.guitoolkit.state.State;
import com.itsmavey.guitoolkit.storage.Storage;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.IntPredicate;
import java.util.function.Supplier;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * A rectangle of a menu with its own coordinates, starting at (0, 0) in its top left corner. A {@link MenuView} is the
 * pane that covers the whole window, so anything that builds a pane can also build a menu.
 */
public class Pane {

    private final MenuView view;
    private final int width;
    private final int height;
    private final int[] slots;
    private final Element[] elements;
    private final Element[] backdrop;
    private final List<Pane> children = new ArrayList<>();
    private final List<BiConsumer<Player, Click>> clickHandlers = new ArrayList<>();
    private int priority;
    private boolean visible = true;
    private Mask mask;

    Pane(MenuView view, int width, int height, int[] slots) {
        this.view = view;
        this.width = width;
        this.height = height;
        this.slots = slots;
        this.elements = new Element[slots.length];
        this.backdrop = new Element[slots.length];
    }

    public MenuView view() {
        return view;
    }

    public final int width() {
        return width;
    }

    public final int height() {
        return height;
    }

    public final <E extends Element> E place(int x, int y, E element) {
        return place(cell(x, y), element);
    }

    /**
     * Places an element by cell number, counted left to right, then top to bottom.
     */
    public final <E extends Element> E place(int cell, E element) {
        Objects.requireNonNull(element, "element");
        if (cell < 0 || cell >= elements.length || !hasSlot(cell)) {
            throw new IndexOutOfBoundsException("This " + width + "x" + height + " pane has no slot at cell " + cell);
        }
        put(elements, cell, element);
        return element;
    }

    public final <C extends Component> C place(int x, int y, C component) {
        component.build(pane(x, y, component.width(), component.height()));
        return component;
    }

    /**
     * Places an element in the next free cell and fails when there is none.
     */
    public final <E extends Element> E add(E element) {
        int[] free = freeCells();
        if (free.length == 0) {
            throw new IllegalStateException("This " + width + "x" + height + " pane has no free cell left");
        }
        return place(free[0], element);
    }

    public final void clear(int x, int y) {
        put(elements, cell(x, y), null);
    }

    public final Button item(int x, int y, Item item) {
        return place(x, y, Button.of(item));
    }

    public final Button item(int x, int y, Supplier<Item> item) {
        return place(x, y, Button.of(item));
    }

    public final Button button(int x, int y, Item item, Consumer<Player> onClick) {
        return place(x, y, Button.of(item).onClick(onClick));
    }

    public final Button button(int x, int y, Item item, BiConsumer<Player, Click> onClick) {
        return place(x, y, Button.of(item).onClick(onClick));
    }

    public final Button button(int x, int y, Supplier<Item> item, Consumer<Player> onClick) {
        return place(x, y, Button.of(item).onClick(onClick));
    }

    public final Button button(int x, int y, Supplier<Item> item, BiConsumer<Player, Click> onClick) {
        return place(x, y, Button.of(item).onClick(onClick));
    }

    public final Toggle toggle(int x, int y, Item on, Item off, BiConsumer<Player, Boolean> onChange) {
        return place(x, y, Toggle.of(on, off).onChange(onChange));
    }

    public final Toggle toggle(int x, int y, Item on, Item off, MutableState<Boolean> value) {
        return place(x, y, Toggle.of(on, off, value));
    }

    public final <T> Cycle<T> cycle(int x, int y, List<T> options, Function<? super T, Item> render, BiConsumer<Player, T> onChange) {
        return place(x, y, Cycle.of(options, render).onChange(onChange));
    }

    public final Counter counter(int x, int y, Item item, int initial, BiConsumer<Player, Integer> onChange) {
        return place(x, y, Counter.of(item, initial).onChange(onChange));
    }

    public final Counter counter(int x, int y, Item item, MutableState<Integer> value) {
        return place(x, y, Counter.of(item, value));
    }

    public final TextInput input(int x, int y, Item item, String initial, BiConsumer<Player, String> onSubmit) {
        return place(x, y, TextInput.of(item, initial).onSubmit(onSubmit));
    }

    public final StorageRegion storage(int x, int y, int width, int height, Storage storage) {
        return new StorageRegion(this, cells(x, y, width, height), storage);
    }

    /**
     * Shows a storage in every cell the layout marks with this key.
     */
    public final StorageRegion storage(char key, Storage storage) {
        return new StorageRegion(this, cells(key), storage);
    }

    /**
     * Describes the pane as rows of text, one character per cell. A space stays empty.
     */
    public final void layout(String... rows) {
        mask = Mask.parse(width, height, rows);
    }

    public final void bind(char key, Item item) {
        bind(key, index -> Button.of(item));
    }

    public final void bind(char key, Supplier<Item> item) {
        bind(key, index -> Button.of(item));
    }

    public final void bind(char key, Item item, Consumer<Player> onClick) {
        bind(key, index -> Button.of(item).onClick(onClick));
    }

    /**
     * Creates one element per cell with this key. The factory receives 0 for the first cell, 1 for the second, and so on.
     */
    public final void bind(char key, IntFunction<? extends Element> factory) {
        int[] cells = cells(key);
        for (int index = 0; index < cells.length; index++) {
            place(cells[index], factory.apply(index));
        }
    }

    public final <T> Pages<T> pages(char key, List<T> items, Function<? super T, Item> render, BiConsumer<Player, T> onClick) {
        return pages(key, State.fixed(new ArrayList<>(items)), render, onClick);
    }

    /**
     * Pages over a list that may change. Pass a lambda to read it again on every redraw, or a state to follow it.
     */
    public final <T> Pages<T> pages(char key, State<List<T>> items, Function<? super T, Item> render, BiConsumer<Player, T> onClick) {
        return new Pages<>(this, cells(key), items, render, onClick);
    }

    /**
     * Pages over every cell that is still free.
     */
    public final <T> Pages<T> pages(State<List<T>> items, Function<? super T, Item> render, BiConsumer<Player, T> onClick) {
        return new Pages<>(this, freeCells(), items, render, onClick);
    }

    public final <T> Scroll<T> scroll(char key, List<T> items, Function<? super T, Item> render, BiConsumer<Player, T> onClick) {
        return scroll(key, State.fixed(new ArrayList<>(items)), render, onClick);
    }

    public final <T> Scroll<T> scroll(char key, State<List<T>> items, Function<? super T, Item> render, BiConsumer<Player, T> onClick) {
        return new Scroll<>(this, cells(key), items, render, onClick);
    }

    /**
     * Fills the free cells, repeating the items in order.
     */
    public final void fill(Item... items) {
        fillWhere(cell -> true, items);
    }

    public final void border(Item... items) {
        fillWhere(cell -> cell % width == 0 || cell % width == width - 1 || cell < width || cell >= elements.length - width, items);
    }

    public final void row(int y, Item... items) {
        requireLine("row", y, height);
        fillWhere(cell -> cell / width == y, items);
    }

    public final void column(int x, Item... items) {
        requireLine("column", x, width);
        fillWhere(cell -> cell % width == x, items);
    }

    /**
     * Shows an item wherever nothing else in this pane does.
     */
    public final void background(Item item) {
        for (int cell = 0; cell < backdrop.length; cell++) {
            if (hasSlot(cell)) {
                put(backdrop, cell, item == null ? null : Button.of(item));
            }
        }
    }

    /**
     * Adds a pane on top of this one. Panes with a higher priority cover those with a lower one, then newer cover older.
     */
    public final Pane pane(int x, int y, int width, int height) {
        int[] cells = cells(x, y, width, height);
        int[] childSlots = Arrays.stream(cells).map(cell -> slots[cell]).toArray();
        Pane child = new Pane(view(), width, height, childSlots);
        children.add(child);
        rearrange();
        return child;
    }

    public final Pane pane(int x, int y, int width, int height, Consumer<? super Pane> content) {
        Pane child = pane(x, y, width, height);
        content.accept(child);
        return child;
    }

    /**
     * Adds a pane at the first place, from the top left, where it covers nothing. Fails when it fits nowhere.
     */
    public final Pane pack(int width, int height) {
        return findRoom(Direction.HORIZONTAL, width, height)
                .orElseThrow(() -> new IllegalStateException("No room left for a " + width + "x" + height + " pane"));
    }

    /**
     * Like {@link #pack(int, int)}, but leaves the pane out and returns false when it fits nowhere.
     */
    public final boolean pack(int width, int height, Consumer<? super Pane> content) {
        return pack(Direction.HORIZONTAL, width, height, content);
    }

    /**
     * Tries the places row by row when HORIZONTAL, and column by column when VERTICAL.
     */
    public final boolean pack(Direction order, int width, int height, Consumer<? super Pane> content) {
        Optional<Pane> packed = findRoom(order, width, height);
        packed.ifPresent(content);
        return packed.isPresent();
    }

    /**
     * Sees every click on this pane before the slot itself does, unless another pane covers the slot. An outer pane sees
     * the click before the panes inside it.
     */
    public void onClick(BiConsumer<Player, Click> action) {
        clickHandlers.add(Objects.requireNonNull(action, "action"));
    }

    public final Pane priority(int priority) {
        this.priority = priority;
        rearrange();
        return this;
    }

    public final Pane visible(boolean visible) {
        this.visible = visible;
        rearrange();
        return this;
    }

    public final boolean isVisible() {
        return visible;
    }

    /**
     * Turns a square pane clockwise.
     */
    public final Pane rotate(int degrees) {
        if (width != height || degrees % 90 != 0) {
            throw new IllegalArgumentException("Only square panes turn, in steps of 90 degrees; got "
                    + width + "x" + height + " by " + degrees);
        }
        for (int turn = 0; turn < Math.floorMod(degrees / 90, 4); turn++) {
            remap((x, y) -> cell(width - 1 - y, x));
        }
        return this;
    }

    public final Pane flip(Direction direction) {
        remap((x, y) -> direction == Direction.HORIZONTAL ? cell(width - 1 - x, y) : cell(x, height - 1 - y));
        return this;
    }

    public final SlotIterator iterator(Direction direction) {
        return new SlotIterator(this, direction);
    }

    public final Flow flow(Direction direction) {
        return new Flow(this, direction);
    }

    final int cell(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height || !hasSlot(y * width + x)) {
            throw new IndexOutOfBoundsException("(" + x + ", " + y + ") is not a slot of this " + width + "x" + height + " pane");
        }
        return y * width + x;
    }

    final int[] cells(char key) {
        if (mask == null) {
            throw new IllegalStateException("Call layout(...) before using layout keys");
        }
        return mask.cells(key);
    }

    final boolean hasSlot(int cell) {
        return slots[cell] != WindowType.HOLE;
    }

    final int slotAt(int cell) {
        return slots[cell];
    }

    final boolean isFree(int cell) {
        return hasSlot(cell) && elements[cell] == null
                && children.stream().noneMatch(child -> child.covers(slots[cell]));
    }

    final int[] freeCells() {
        int[] free = new int[elements.length];
        int count = 0;
        for (int cell = 0; cell < elements.length; cell++) {
            if (isFree(cell)) {
                free[count++] = cell;
            }
        }
        return Arrays.copyOf(free, count);
    }

    final void stackOnto(Element[] tops) {
        if (!visible) {
            return;
        }
        push(backdrop, tops);
        push(elements, tops);
        childrenFromTheBottom().forEach(child -> child.stackOnto(tops));
    }

    final void collectHandlers(int slot, List<BiConsumer<Player, Click>> found) {
        found.addAll(clickHandlers);
        childrenFromTheBottom().filter(child -> child.covers(slot)).reduce((lower, upper) -> upper)
                .ifPresent(child -> child.collectHandlers(slot, found));
    }

    private void push(Element[] layer, Element[] tops) {
        for (int cell = 0; cell < layer.length; cell++) {
            if (layer[cell] != null) {
                layer[cell].placeOver(tops[slots[cell]]);
                tops[slots[cell]] = layer[cell];
            }
        }
    }

    private void put(Element[] layer, int cell, Element element) {
        view().requireMainThread();
        if (element != null) {
            element.attach(view(), slots[cell]);
        }
        if (layer[cell] != null) {
            layer[cell].detach();
        }
        layer[cell] = element;
        rearrange();
    }

    private Optional<Pane> findRoom(Direction order, int width, int height) {
        int columns = Math.max(0, this.width - width + 1);
        int rows = Math.max(0, this.height - height + 1);
        for (int place = 0; place < columns * rows; place++) {
            int x = order.x(place, columns, rows);
            int y = order.y(place, columns, rows);
            if (hasRoom(x, y, width, height)) {
                return Optional.of(pane(x, y, width, height));
            }
        }
        return Optional.empty();
    }

    private boolean hasRoom(int x, int y, int width, int height) {
        return IntStream.range(0, width * height).allMatch(index -> isFree((y + index / width) * this.width + x + index % width));
    }

    private void requireLine(String line, int index, int count) {
        if (index < 0 || index >= count) {
            throw new IndexOutOfBoundsException("This " + width + "x" + height + " pane has no " + line + " " + index);
        }
    }

    private void fillWhere(IntPredicate wanted, Item... items) {
        if (items.length == 0) {
            throw new IllegalArgumentException("At least one item is needed");
        }
        int index = 0;
        for (int cell = 0; cell < elements.length; cell++) {
            if (wanted.test(cell) && isFree(cell)) {
                place(cell, Button.of(items[index++ % items.length]));
            }
        }
    }

    private int[] cells(int x, int y, int width, int height) {
        if (width < 1 || height < 1) {
            throw new IllegalArgumentException("An area needs at least one column and row, got " + width + "x" + height);
        }
        int[] cells = new int[width * height];
        for (int index = 0; index < cells.length; index++) {
            cells[index] = cell(x + index % width, y + index / width);
        }
        return cells;
    }

    private void remap(CellMapping mapping) {
        if (!children.isEmpty()) {
            throw new IllegalStateException("Turn or flip a pane before adding panes inside it");
        }
        int[] before = slots.clone();
        for (int cell = 0; cell < slots.length; cell++) {
            slots[cell] = before[mapping.target(cell % width, cell / width)];
            for (Element element : new Element[]{elements[cell], backdrop[cell]}) {
                if (element != null) {
                    element.moveTo(slots[cell]);
                }
            }
        }
        rearrange();
    }

    final boolean covers(int slot) {
        return visible && Arrays.stream(slots).anyMatch(own -> own == slot);
    }

    private Stream<Pane> childrenFromTheBottom() {
        return children.stream().sorted(Comparator.comparingInt(child -> child.priority));
    }

    private void rearrange() {
        view().rearranged();
    }

    @FunctionalInterface
    private interface CellMapping {

        int target(int x, int y);
    }
}
