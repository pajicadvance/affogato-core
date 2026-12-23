# Affogato Core

This is a core mod used in my modpacks that provides features, tweaks, tools and utilities to modify game behavior which cannot be modified by regular means. It provides a config powered by Fzzy Config that allows toggling features and tweaks on and off and using the tools and utilities provided in the mod for your own needs. All options are off by default so you can easily install this in your modpack and set it up however you want.

The config comes with two presets: Affogato, which applies the settings used in my modpacks, and Disable All, which resets everything to vanilla defaults. When the current settings don't match either preset, the preset option shows Custom.

Features:
- Adjust durability, mining speed, attack damage and attack speed of any item. Each modification targets a list of item IDs and item tag IDs.
- Adjust exhaustion values for all vanilla actions and a few additional actions that don't cause any exhaustion in vanilla.
- Specify loot replacements, which replace one item with another item in every loot table.
- Add Totems of Undying to chest loot tables with a configurable chance per loot table.
- Exclude enchantments from random loot, keeping them only in loot tables that explicitly add them.
- Add Channeling and Riptide enchanted books to elder guardian drops.
- Add Frost Walker enchanted books to ancient city ice box chests, with a configurable chance.
- Make curse enchanted books obtainable only from desert pyramid chests, with a configurable chance.
- Allow resetting trial vaults by inserting an emerald block.
- Modify generation rules for ancient debris: vein sizes, minimum amount, air exposure and height limit.
- Remove all XP rewards from cooking recipes.
- Specify the XP reward for smelting and blasting recipes which match the specified input or output item. These take priority over removing XP rewards from cooking recipes.
- Adjust the amount of XP dropped from mining ore or any other block that drops XP.
- Prevent XP drops from all mobs, fishing, trading, and Ender Dragon kills after the first.
- Adjust the delay between drowned trident throws.
- Reduce the knockback of the ravager roar with a multiplier.
- Reduce the durability damage shields take from projectiles.
- Disable rapid healing. Works with AppleSkin.
- Adjust the time required to eat food items.
- Cancel eating on taking damage, excluding damage sources specified in the `affogatocore:no_eat_cancel` tag.
- Adjust the light level of torches and copper torches.
- Adjust the friction of ice and blue ice.
- Prevent Riptide from working in rain.
- Make hoglins spawn only on crimson nylium.
- Make Frost Walker freeze water ahead of the player, so players moving at high speeds can't outrun the effect.
- Allow mining obsidian, crying obsidian and respawn anchors with iron tools.
- Allow andesite, granite, diorite and tuff in recipes that use cobblestone variants for stone tools and crafting.
- Prevent rerolling villager professions by breaking their workstation.
- Suppress the log warning about world generation reading outside its write zone.
- Restore client interpolation for minecarts using the old movement behavior while the experimental minecart movement is enabled (as with Audaki Cart Engine), which otherwise makes them snap between position updates.
- Right-click crop harvest, supports Farmer's Delight crops.
- Prevent duplicating TNT, carpets and rails with pistons.
- Villager Wedding Rings: Villagers only breed after a player gives one of them a Wedding Ring, on top of the usual food and free bed. Both villagers need a certain amount of gossip with that player. Each ring allows one birth, and a couple that had a child can't be engaged again.
- Villager twins and triplets: Configurable chances for villager breeding to produce twins or triplets.
- Villager trade cost multipliers: Configurable multipliers for the emerald cost of trades selling enchanted books and items, the emerald cost of trades selling unenchanted tools, weapons and armor, and the amount of farming produce villagers want for one emerald.
- Night Vision Nuke: Makes night vision unobtainable in survival by removing its brewing recipes, replacing it with invisibility in loot and suspicious stew, and removing it from advancement requirements.
- Hard Difficulty Default: Difficulty on create world screen defaults to Hard and freshly created servers default to Hard in server.properties.
- Guidance Advancements: Adds advancements and rewrites vanilla advancement descriptions to explain gameplay changes made by other features and supported mods. Each one is only added when the feature or mod it describes is enabled.

Mod integration:
- Farmer's Delight: Adjust the nutrition and saturation of cake slices. Also applies to eating vanilla cake.
- CliffTree: Remove leftover jigsaw blocks with no template pool from shipwreck structures, which cause log warnings when shipwrecks generate.
- CliffTree + Serene Seasons: Add CliffTree biomes to Serene Seasons biome tags, so CliffTree rivers, oceans, shores and caves have no seasons, hot biomes use tropical seasons, and the bog changes color less, matching their vanilla counterparts.
- Enderscape: Add Stun Burst enchanted books to end city chests, with a configurable chance.
- Chalk: Only add chalk loot to village chests.
- Dungeons and Taverns + Penchant: Add Dungeons and Taverns enchantments to the Penchant unique enchantments tag.

Client features:
- Shader presets: If Iris is installed and shader preset files are provided, creates shader presets that can be switched from the Sodium video settings.
- Disable LambdaBetterGrass layers.
- Remove splash texts added by mods.
- JEI: Show example recipes for special crafting recipes from Reliable Nametags, Enderscape and Farmer's Delight, and a cauldron filling category for Toil and Trouble.
- Suppress the log warning about the Vulkan swapchain being out of date.
- Fix abrupt block light color changes between biomes with the Delight-map resource pack, and make its block light color follow biome block light tints.
- Restore the vanilla block light falloff and brightness setting behavior with the Delight-map resource pack, so light sources reach as far as in vanilla.

Packs (toggleable via config):
- Affogato Early Game Changes:
    - Hides wooden and stone tools and removes their recipes.
    - Adds flint tools (replaces wooden tools).
    - Flint axe has a recipe path that can be crafted in a 2x2 grid.
    - Requires using an axe for getting drops from logs.
    - Increases flint drop chance from gravel blocks.
    - Increases stick drop chance from leaves.
    - Increases apple drop chance from leaves which drop them.
    - If Farmer's Delight is present, makes shoveling gravel on the cutting table always drop flint.
    - Allows copper ore to be mined with flint tools.
    - Adapts affected vanilla advancements and adds a few extra ones.
    - Reworks the vanilla in-game tutorial to match the changes above.
    - Gives wither skeletons golden swords instead of stone swords.
    - Increases jungle sapling drop chance from jungle leaves.
- Affogato Anti-Farm Package:
    - Removes mob drops which most resource farms rely on. Also covers Deeper Delvings mobs.
    - Increases mob loot drop chances and quantities across the board.
    - Reduces the amount of iron and gold required in recipes using them.
    - Increases the amount of quartz dropped from quartz ore.
    - Prevents using wool, blaze rods, and dried kelp blocks as fuel.
    - If Rewithered is present, matches wither skeleton wither arrow drops to stray and bogged tipped arrow drops.
- Affogato Villager Trade Rebalance:
    - Removes the Cleric's Bottle o' Enchanting trade, the Farmer's Golden Carrot trade and the Butcher's Dried Kelp Block trade.
    - Replaces the Fletcher's stick trade with a trade for 16 logs of the wood that grows in the villager's biome, falling back to oak.
    - If Farmer's Delight is present, the Butcher sells 1 Ham for 3 emeralds in place of the Dried Kelp Block trade.
- Affogato Recipe Additions:
    - Allows crafting crying obsidian by combining obsidian and a ghast tear.
    - Allows crafting glowstone dust by combining redstone and blaze powder.
    - If Farmer's Delight is present, replaces the cake recipe with one using milk bottles, sugar, sweet berries, an egg, pie crust and apple cider.
- Affogato Structure Shulker Box Replacement:
    - If Deeper Delvings is present, replaces shulker boxes in End structures from vanilla, Enderscape and Dungeons and Taverns with Purpur Reliquaries. The loot stays the same.
- Hold My Items Stab Animations (client config): If Hold My Items is present, attacking with Farmer's Delight knives and the Enderscape dagger plays a stabbing animation.
- Affogato Language Overrides (client config):
    - Replaces certain item names and item descriptions.
