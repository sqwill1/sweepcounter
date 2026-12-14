# SweepCounter

Client-side Fabric mod project for Minecraft 26.2 / Java 25.

## Build
1. Open the folder in IntelliJ IDEA as a Gradle project.
2. Make sure Gradle runs on Java 25.
3. Run `gradle build`.
4. The remapped jar is in `build/libs/`.

## Commands
- `/sweepcloak` — calculate for 150 missing unique shards.
- `/sweepcloak <count>` — calculate for the supplied number.
- `/sweepcalc` and `/sweepcalc <count>` — aliases.

## Current behavior / important limitations
- The Bazaar request is asynchronous (`HttpClient.sendAsync`).
- The public Bazaar endpoint does not require an API key.
- The implementation reads product IDs beginning with `ATTRIBUTE_SHARD_`.
- It uses the best current order from the Bazaar order summaries. To instant-buy, the player consumes sell orders (`sell_summary`); to create a buy order, use existing buy orders (`buy_summary`). These are not the `quick_status` weighted-average fields.
- Product display names are generated from IDs. Hypixel Bazaar does not provide localized item display names in this response, so `/bz <generated name>` may need manual correction for some IDs.
- The `SWEEP` label is heuristic (product ID contains `SWEEP`). Add verified IDs to the classifier if Hypixel uses IDs that do not contain this token.
- Unlock tracking is manual in this starter: add IDs to `UNLOCKED` through `SweepState.markUnlocked`. A GUI/Attribute Menu parser is deliberately not guessed because Hypixel's custom GUI layout is server-controlled and may change.
- The GUI's "Refresh Prices" button refreshes prices without blocking rendering. Clicking a row copies `/bz <display name>`.

## 26.2 mappings note
Minecraft 26.x uses Mojang's unobfuscated class names, not Yarn. Consequently this project uses `GuiGraphics`, `Component`, and Mojang package names rather than Yarn's `DrawContext` / `Text` / `Identifier`. Do not add a Yarn mappings dependency for 26.2.
