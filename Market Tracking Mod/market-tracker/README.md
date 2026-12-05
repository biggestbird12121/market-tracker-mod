# Market Tracker (Fabric, Minecraft 26.3)

Display-only: reads item lore in chest-style menus, logs unit prices, shows median/low/high,
and highlights AH listings that profit after the 2% sales tax. It never clicks or buys.

## Build
- JDK 25 (26.x requires it), Gradle 9.x.
- No wrapper is included. Run `gradle wrapper` once in this folder (or copy gradlew + gradle/ from
  FabricMC/fabric-example-mod, branch 26.2), then `./gradlew build`.
- Jar: build/libs/market-tracker-1.0.0.jar -> .minecraft/mods/ alongside Fabric API 0.168.0+26.3.

## Notes
- 26.x is unobfuscated, so code uses Mojang names (Component, ItemStack, AbstractContainerScreen...).
- If the mixin crashes with "could not find any targets matching extractSlot", the method signature
  changed; check AbstractContainerScreen in the 26.3 sources (`./gradlew genSources`).
- If no prices get logged, hover an /ah listing and check how the price line is worded; adjust
  Config.PRICE_LINE_KEYWORD or the regex in PriceParser.
- Prices saved to .minecraft/config/markettracker-prices.json. Tweak tax/thresholds in Config.java.

## Build without installing anything (GitHub Actions)
1. Create a free GitHub account and a new repository.
2. Upload the contents of this folder (including the hidden .github folder) to the repo's main branch.
3. Open the Actions tab -> "Build jar" -> wait for it to finish (a few minutes).
4. Open the finished run and download the "market-tracker-jar" artifact. Unzip it to get the .jar.
