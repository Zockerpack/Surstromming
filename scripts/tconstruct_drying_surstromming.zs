
## Drying rack: cooked fish ferments into Surströmming instead of turning into leather
## Needs CraftTweaker, ModTweaker, Tinkers' Antique and the Surströmming mod.

# Tinkers registers this for <minecraft:cooked_fish:*>, so cooked salmon is covered too.
# Only this one leather recipe is removed; the other cooked meats still give leather.

mods.tconstruct.Drying.removeRecipe(<minecraft:leather>, <minecraft:cooked_fish>);

# Same time as the leather recipe: 8m 30s. ModTweaker passes this to Tinkers as ticks.
mods.tconstruct.Drying.addRecipe(<surstromming:surstromming>, <minecraft:cooked_fish:*>, 10200);
