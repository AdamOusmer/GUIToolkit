# 2. Own containers for anvil, beacon, merchant and enchanting windows

Status: accepted, 2026-12-23

Inventories that Bukkit creates for these windows look right but do not work: typed names, chosen effects and selected trades never reach the plugin. A merchant even opens as a chest, and an enchanting table lacks its second slot, which shifts every slot below it.

The `v1_8_R3` module therefore opens its own containers with the packet each window needs. This replaced the AnvilGUI library, which covered one of the four windows and would have needed its own rules for clicks, titles and navigation. Supporting another server version means writing these containers again.

In an anvil, workbench or merchant window the client fills the result slot itself whenever another slot or the typed name changes, and it asks levels for a new name. The toolkit therefore sends the result and the cost again after everything else, and the whole window after a click.
