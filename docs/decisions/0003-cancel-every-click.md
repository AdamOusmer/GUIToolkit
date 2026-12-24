# 3. Cancel every click and move the items ourselves

Status: accepted, 2026-12-23

Menus could let the server move items in some slots and cancel the rest. Item duplication in menu libraries usually comes from that mix: shift clicks, double clicks, number keys and drags reach slots that the clicked slot says nothing about.

The toolkit cancels every click and drag on a menu, works out the result on its own `Storage` slots and draws it. Buttons can never give away their item, and several players can use one storage. The price is that `Transfer` and `ItemMover` have to copy how the server moves items. Clicks that stay inside the player's own inventory are left to the server when a menu unlocks it.
