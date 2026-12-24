# Performance

`MenuBenchmark` times menus next to chests written directly against Bukkit, on the server's own classes and with a fake client. Each value includes the server tick that sends the change. The times are the medians of six runs on 2026-12-23, on an Apple M1 Pro with Java 27 and other programs running. Single runs took up to about twice as long, so read them as an order of magnitude. The memory hardly varied.

| Work | Way | Time | Memory |
|---|---|---:|---:|
| Open and close a menu of 54 items | By hand | 55.5 µs | 196.3 kB |
| | GUIToolkit | 102.2 µs | 241.3 kB |
| Change 1 of 54 items | By hand, only that slot | 1.8 µs | 3.0 kB |
| | By hand, redrawing all | 33.2 µs | 128.0 kB |
| | GUIToolkit | 2.7 µs | 3.9 kB |
| Turn a page of 45 items | By hand | 36.5 µs | 132.5 kB |
| | GUIToolkit | 69.3 µs | 160.3 kB |
| Click a button | By hand | 9.9 µs | 30.9 kB |
| | GUIToolkit | 10.1 µs | 32.1 kB |
| A tick in which nothing changes | By hand | 1.0 µs | 0.0 kB |
| | GUIToolkit | 1.0 µs | 0.0 kB |
| Change 1 item for 50 viewers | By hand, one inventory for all | 83.7 µs | 61.4 kB |
| | By hand, an inventory for each | 104.2 µs | 152.7 kB |
| | GUIToolkit, a view for each | 178.6 µs | 191.7 kB |

- A click and an idle menu cost the same as by hand, and a changed item about a microsecond more. Refilling the window to change one item, which some libraries do on every update, takes about ten times as long and sends more than fifty times the bytes.
- Opening a menu and turning a page cost up to twice as much as by hand. That is about 0.1 ms, or 0.2 % of a tick.
- When 50 players see a state change, each in a view of their own, it costs about 0.2 ms.

`MenuCostTest` checks on every build that opening a menu, changing an item and a cancelled click send the same packets as a chest written by hand.

No other library was run for this. To measure again, put a Spigot 1.8.8 server jar at `run/spigot.jar` and run:

```
mvn test -pl toolkit -am -Dtest=MenuBenchmark -Dsurefire.failIfNoSpecifiedTests=false
```
