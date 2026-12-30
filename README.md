# Ashes of the Domain — Theory of Toolbox

Theory of Toolbox overhauls Starsector's colony economy and trade. It also provides the production browser used by Vaults of Knowledge.

## Installation

This update requires **Theory of Toolbox 2.0.2** for Starsector 0.98.5a-RC10. It replaces `jars/AoTDToolboxTheory.jar` and keeps your existing assets and settings.

1. Close Starsector. If needed, install [the full mod by Kaysaar](https://github.com/Kaysaar/AoTD-ToolboxTheory/releases/tag/2.0.2) and its dependencies, [LazyLib 3.0+](https://github.com/LazyWizard/lazylib/releases), [AshLib 2.3.1](https://github.com/Kaysaar/Kaysaar-AshLib/releases/tag/2.3.1) and [Building Menu Overhaul 2.2.1](https://github.com/Kaysaar/Building-Menu-Overhaul/releases/tag/2.2.1).
2. Back up `jars/AoTDToolboxTheory.jar` outside the mod folder.
3. Extract [AoTD-ToolboxTheory-2.0.2-xcore.1.zip](https://github.com/mordzerat/AoTD-ToolboxTheory/releases/download/v2.0.2-xcore.1/AoTD-ToolboxTheory-2.0.2-xcore.1.zip) into the folder containing this mod’s `mod_info.json`. Allow the existing JAR to be replaced.
4. Enable the mod and its dependencies in the launcher. Enable [xCORE 1.1.0](https://github.com/mordzerat/xCORE/releases/tag/v1.1.0) for background work.

If xCORE is disabled or busy, calculations run locally. To undo the update, close Starsector and put the original JAR back.

Use the [AshLib update](https://github.com/mordzerat/Kaysaar-AshLib/releases/tag/v2.3.1-xcore.1) to delay loading hidden Command tabs until you select them.

## Command and Intel

The **Domain** tab loads each section on first use and remembers your last selection. Contract updates still run when you open Command.

xCORE can prepare the Commodity Data log and sort and format shortage bulletins with eight or more orders. Intel checks the current status of each order when you view the bulletin.

## Production search

Type part of a blueprint name to filter the list. Direct matches come first. The browser also finds names within two edits of your search. For lists of 64 or more rows, xCORE can rank the matches while the current list stays visible.

[Nexerelin](https://fractalsoftworks.com/forum/index.php?topic=9175) and [Hazard Mining Incorporated](https://fractalsoftworks.com/forum/index.php?topic=13236) add optional market integrations.

## Development

The [release source](https://github.com/mordzerat/AoTD-ToolboxTheory/tree/v2.0.2-xcore.1) targets Java 17. The update was built and tested with Mikohime’s JDK 28 beta, build 29. Add `xCORE.jar` to the compile classpath alongside Starsector and the mod dependencies. Keep xCORE classes out of `AoTDToolboxTheory.jar`.

Compile the programs in `tests` separately. Run them with assertions enabled (`-ea`) both with and without xCORE on the runtime classpath. Pass `jobs` with xCORE enabled to simulate campaign frames.
