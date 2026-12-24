package com.itsmavey.guitoolkit.annotation;

import com.itsmavey.guitoolkit.Click;
import com.itsmavey.guitoolkit.Drag;
import com.itsmavey.guitoolkit.Menu;
import com.itsmavey.guitoolkit.MenuView;
import com.itsmavey.guitoolkit.annotation.elsewhere.MenuInAnotherPackage;
import com.itsmavey.guitoolkit.testing.TestMenus;
import com.itsmavey.guitoolkit.testing.TestPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.DragType;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class AnnotatedMenuTest {

    private static final int OUTSIDE = -999;

    private final TestMenus toolkit = new TestMenus();
    private final TestPlayer player = toolkit.player("Alex");

    @Test
    public void markedMethodsHandleTheirEvents() {
        Everything everything = new Everything();
        toolkit.open(player, everything.menu());

        toolkit.click(player, 3);
        toolkit.click(player, 12);
        toolkit.click(player, OUTSIDE);
        toolkit.drag(player, DragType.EVEN, 1, 2);
        toolkit.escape(player);

        assertEquals(Arrays.asList("render", "open Alex", "click 3", "click 12", "own 12", "outside Alex", "drag [1, 2]", "close Alex"),
                everything.events);
    }

    @Test
    public void aFailingHandlerIsReportedWithItsCause() {
        toolkit.open(player, new Failing().menu());

        toolkit.click(player, 0);

        assertEquals("no stock", toolkit.problems().get(0).getThrown().getCause().getMessage());
    }

    @Test
    public void anOverridingMethodReplacesTheInheritedOne() {
        Overriding overriding = new Overriding();
        toolkit.open(player, overriding.menu());

        toolkit.click(player, 3);

        assertEquals(Arrays.asList("render", "open Alex", "overridden 3"), overriding.events);
    }

    @Test
    public void twoMethodsForOneEventAreRefused() {
        assertRefused(Ambiguous::new, "both handle CLICK");
    }

    @Test
    public void aPrivateMethodIsNotReplacedByOneWithTheSameName() {
        assertRefused(Repeating::new, "both handle CLICK");
    }

    @Test
    public void aMethodHiddenInAnotherPackageIsNotReplacedByOneWithTheSameName() {
        assertRefused(Distant::new, "both handle CLICK");
    }

    @Test
    public void aWrongParameterIsRefused() {
        assertRefused(Mistaken::new, "needs one Click parameter to handle CLICK");
    }

    private static void assertRefused(Runnable creation, String reason) {
        try {
            creation.run();
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage(), e.getMessage().endsWith(reason));
            return;
        }
        fail("Expected a refusal that ends with: " + reason);
    }

    private static class Everything extends AnnotatedMenu {

        final List<String> events = new ArrayList<>();

        Everything() {
            super(layout -> Menu.chest(1, "Everything", layout));
        }

        @Override
        protected void render(MenuView view) {
            events.add("render");
        }

        @Handles(MenuEvent.OPEN)
        private void greet(Player visitor) {
            events.add("open " + visitor.getName());
        }

        @Handles(MenuEvent.CLICK)
        void onClick(Click click) {
            events.add("click " + click.slot());
        }

        @Handles(MenuEvent.PLAYER_INVENTORY_CLICK)
        void onOwnItem(Click click) {
            events.add("own " + click.slot());
        }

        @Handles(MenuEvent.OUTSIDE_CLICK)
        void onOutside(Player visitor) {
            events.add("outside " + visitor.getName());
        }

        @Handles(MenuEvent.DRAG)
        void onDrag(Drag drag) {
            events.add("drag " + drag.slots());
        }

        @Handles(MenuEvent.CLOSE)
        void onLeave(Player visitor) {
            events.add("close " + visitor.getName());
        }
    }

    private static final class Overriding extends Everything {

        @Override
        @Handles(MenuEvent.CLICK)
        void onClick(Click click) {
            events.add("overridden " + click.slot());
        }
    }

    private abstract static class Plain extends AnnotatedMenu {

        Plain() {
            super(layout -> Menu.chest(1, "Plain", layout));
        }

        @Override
        protected void render(MenuView view) {
        }
    }

    private static final class Failing extends Plain {

        @Handles(MenuEvent.CLICK)
        void buy(Click click) throws Exception {
            throw new Exception("no stock");
        }
    }

    private static final class Ambiguous extends Plain {

        @Handles(MenuEvent.CLICK)
        void first(Click click) {
        }

        @Handles(MenuEvent.CLICK)
        void second(Click click) {
        }
    }

    private static class Discreet extends Plain {

        @Handles(MenuEvent.CLICK)
        private void buy(Click click) {
        }
    }

    private static final class Repeating extends Discreet {

        @Handles(MenuEvent.CLICK)
        private void buy(Click click) {
        }
    }

    private static final class Distant extends MenuInAnotherPackage {

        @Handles(MenuEvent.CLICK)
        void buy(Click click) {
        }
    }

    private static final class Mistaken extends Plain {

        @Handles(MenuEvent.CLICK)
        void buy(Player visitor) {
        }
    }
}
