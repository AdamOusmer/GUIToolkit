# 4. Take over the open window for a menu of the same shape

Status: accepted, 2026-12-23

Opening a menu from another one closed the first window and opened a second. The player hardly sees that, but other plugins get a close and an open event for every page of a shop, and the item on the cursor has to be moved out of the way.

A menu with the same type, number of rows and covered inventory now reuses the open inventory. The window gets a new id although it stays open: with the old id, a second click made before the player saw the new menu would press whatever lies in that slot now. Bukkit's `Inventory.getTitle()` keeps the title the window was opened with, as it already did after a change of title. Anvil, beacon, merchant and enchanting windows are always opened anew, because each container reports typed names, trades and effects to its own menu.

Slots are also sent as soon as they are drawn. The server compares only type, amount and damage each tick and looks at names and lore every 20 ticks, so a countdown in a name would lag by up to a second. A slot that is drawn again without a change is not sent.
