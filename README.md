# Surströmming

A Forge mod for Minecraft 1.12.2. It adds a can of Surströmming, the famously smelly Swedish fermented
herring. Eat it and something unpredictable happens, or throw it at someone.

## Getting it

- **Crafting** (shapeless): raw cod + rotten flesh + iron nugget gives 2 cans.
- **Drying rack** (Tinkers' Antique, optional): with the included CraftTweaker script, cooked fish dries
  into Surströmming instead of leather. See [Drying rack script](#drying-rack-script).

Cans stack to 16 and are in the Food creative tab.

## Eating

Hold right-click to eat it. It restores 4 hunger, and you can eat it even when you're full.

Every time you eat it:

- You get 10 seconds of nausea.
- You **stink for 30 seconds**: green particles come off you, everything within 6 blocks gets nausea,
  animals and villagers run away from you, and cats come towards you.
- There's a 50% chance you **vomit**: you lose hunger, get the Hunger effect and spit rotten flesh.
- You get **3 effects** in total: vomit (if it happens) plus random picks from this list:

| Effect | What happens |
|---|---|
| Stench cloud | A toxic green cloud forms around you (nausea, blindness, weakness), you included |
| Fart jet | Gas propulsion pushes you forward, about a jump's height up |
| Elder curse | The elder guardian ghost appears on your screen, plus mining fatigue |
| Fish rain | Raw fish fall from the sky. You can't pick them up and they vanish after 5 seconds |
| Spin | Your head turns around on its own |
| Potion cocktail | 3 random short effects, e.g. speed, night vision, jump boost, blindness |
| Lightning | A lightning bolt strikes you, purely visual: no fire, no damage |
| Fishworks | A burst of firework sparks, and you glow |
| Fumble | Your hotbar gets shuffled |
| Shockwave | Every creature within 8 blocks is flung away from you |
| Scream | The whole server sees you scream something in Swedish |

Each effect sends you a short chat message.

## Throwing

Sneak + right-click to throw the can. When it lands it bursts:

- A small explosion sound and particles. **It never breaks blocks.**
- A creature hit directly takes 3 damage (1.5 hearts).
- Everything within 2 blocks gets a light shove and nausea.
- A stink cloud (nausea, poison, hunger) stays for about 8 seconds.

## Drying rack script

[`scripts/tconstruct_drying_surstromming.zs`](scripts/tconstruct_drying_surstromming.zs) needs
CraftTweaker, ModTweaker and Tinkers' Antique. Copy it into your instance's `scripts/` folder.

Tinkers' drying rack turns cooked fish into leather, which makes no sense. The script removes that recipe
and makes cooked fish (cod and salmon) dry into Surströmming instead. It takes the same time as before:
8m 30s. The other cooked meats still dry into leather.

## Multiplayer

The mod is needed on both the server and the clients.

## Building

ForgeGradle 3 with Gradle 5.6.4 needs Java 8. The Makefile points `JAVA_HOME` at
`/usr/lib/jvm/java-8-openjdk-amd64`; use `make JAVA8_HOME=/path/to/jdk8` for another JDK.

```sh
make build   # build/libs/surstromming-forge-1.12.2-<version>.jar
make run     # start the development client
make clean
```
