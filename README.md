# Ashes of the Domain – Theory of Toolbox

Theory of Toolbox overhauls Starsector's colony economy and trade. It also provides the production browser used by Vaults of Knowledge.

## Installation

1. Install [LazyLib 3.0](https://fractalsoftworks.com/forum/index.php?topic=5444), [AshLib 2.3.1](https://fractalsoftworks.com/forum/index.php?topic=30808) and [Building Menu Overhaul 2.2.1](https://fractalsoftworks.com/forum/index.php?topic=31308) or compatible newer versions.
2. With Starsector closed, extract the [mod release](https://fractalsoftworks.com/forum/index.php?topic=26307) into `mods`. Check that `mod_info.json` sits directly inside the mod folder.
3. Enable Theory of Toolbox and its dependencies in the launcher.

[Nexerelin](https://fractalsoftworks.com/forum/index.php?topic=9175) and [Hazard Mining Incorporated](https://fractalsoftworks.com/forum/index.php?topic=13236) have optional market integrations.

## Command and Intel

The Domain tab builds each section the first time you select it. It remembers your last selection, and contract updates still run when you open Command.

With [xCORE 1.1.0](https://github.com/mordzerat/xCORE) enabled, a background worker can prepare the Commodity Data log and sort and format colony shortage bulletins with eight or more orders. Intel checks the current status of each order when you view the bulletin.

## Production search

Type part of a blueprint name to filter the list. The browser ranks direct matches first and also finds names within two edits of your search.

With xCORE enabled, the browser can match and rank 64 or more rows on a background worker. It keeps the current list visible until results arrive. Searches run locally if jobs are unavailable, busy or late.

## Development

Add `xCORE.jar` to the compile classpath only. Rebuild `jars/AoTDToolboxTheory.jar` to include source changes. Compile the Java files in `tests` together outside the mod JAR. Run each test's main class with assertions enabled (`-ea`), first without xCORE and then with xCORE and the `jobs` argument to simulate campaign frames.
