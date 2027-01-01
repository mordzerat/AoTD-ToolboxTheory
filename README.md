# Ashes of the Domain — Theory of Toolbox

**Unofficial fork** maintained by [mordzerat](https://github.com/mordzerat/AoTD-ToolboxTheory). Original mod by [Kaysaar](https://github.com/Kaysaar/AoTD-ToolboxTheory).

Manage colony production, trade and supply shortages. The Domain tab and production browser bring these reports into Command.

[Download 2.0.5](https://github.com/mordzerat/AoTD-ToolboxTheory/releases/tag/v2.0.5) · [SHA-256](https://github.com/mordzerat/AoTD-ToolboxTheory/releases/download/v2.0.5/SHA256SUMS.txt) · Starsector 0.98.5a-RC10

## Installation

1. Close Starsector and move any previous copy of Theory of Toolbox out of `mods`.
2. Extract [Ashes.of.The.Domain.-.Theory.of.Toolbox.zip](https://github.com/mordzerat/AoTD-ToolboxTheory/releases/download/v2.0.5/Ashes.of.The.Domain.-.Theory.of.Toolbox.zip) into `mods`. Check that `mod_info.json` and `jars/AoTDToolboxTheory.jar` are inside the same mod folder.
3. Install [LazyLib 3.0+](https://github.com/LazyWizard/lazylib/releases), [AshLib 2.3.4](https://github.com/mordzerat/Kaysaar-AshLib/releases/tag/v2.3.4), [Building Menu Overhaul 2.2.3](https://github.com/mordzerat/Building-Menu-Overhaul/releases/tag/v2.2.3). Enable the mod and its dependencies in the launcher.

To use additional CPU cores, enable [xCORE](https://github.com/mordzerat/xCORE/releases/latest) 2.2.6 or newer (requires Java 28). Calculations run locally when xCORE is unavailable.

## Changes in 2.0.5

Travelling on the campaign map takes less work. Each commodity in each market used to check a separate timer on every campaign step. The timer is now part of the commodity's own data, and the extra checks run only while a temporary supply or demand change is active. On a campaign with 81 markets at 6× speed, this update took about 2% of campaign time, down from 11%. The gain in FPS was too small to separate from normal variation between runs.

Temporary changes still end on the same step as before. Saves keep the same format.

## Features

### Command and Intel

The **Domain** tab loads each section on first use and remembers your last selection. Contract updates still run when you open Command.

xCORE can prepare the Commodity Data log and sort and format shortage bulletins as orders arrive. Even a single order can use a worker. Intel checks the current status of each order when you view the bulletin.

### Production search

When you open the production browser, xCORE can sort blueprints by price and count the entries in each filter. Type part of a blueprint name to search. Direct matches come first, followed by names within two edits of your search. For lists of 64 or more rows, xCORE can rank the matches while the current list stays visible.

[Nexerelin](https://fractalsoftworks.com/forum/index.php?topic=9175) and [Hazard Mining Incorporated](https://fractalsoftworks.com/forum/index.php?topic=13236) add optional market integrations.

## Verification

Run `python tools/verify.py` with Python 3.9 or later to check the manifest, version links and runtime JAR. To check a release, download the ZIP and `SHA256SUMS.txt` into the same folder and pass the ZIP path as the final argument.

## Development

The release was compiled with Mikohime’s JDK 28 beta, build 29, targeting Java 17.

Add Starsector, the mod dependencies and `xCORE.jar` to the compile classpath. Keep xCORE classes out of the mod JAR.

Compile the standalone programs in `tests` separately. Run them with assertions enabled (`-ea`) both with and without xCORE.

Work on `main` in [this fork](https://github.com/mordzerat/AoTD-ToolboxTheory). Keep upstream read-only. Never submit pull requests to the original AoTD repositories or companion libraries.
