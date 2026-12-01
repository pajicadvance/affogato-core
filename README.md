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
- Remove all XP rewards from smelting and blasting recipes, while allowing and specifying the XP reward for recipes which match the specified input or output item.
- Adjust the amount of XP dropped from mining ore. Works with Universal Ores.
- Prevent XP drops from all mobs, fishing, trading, and Ender Dragon kills after the first.
- Adjust follow range for blazes, illusioners, pillagers, ravagers and zombies, and the range in which zombies alert other zombies.
- Adjust the delay between drowned trident throws and between enderman attacks.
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
- Night Vision Nuke: Makes night vision unobtainable in survival by removing its brewing recipes, replacing it with invisibility in loot and suspicious stew, and removing it from advancement requirements.
- Hard Difficulty Default: Difficulty on create world screen defaults to Hard and freshly created servers default to Hard in server.properties.
- Guidance Advancements: Adds advancements and rewrites vanilla advancement descriptions to explain gameplay changes made by other features and supported mods. Each one is only added when the feature or mod it describes is enabled.

Mod integration:
- Farmer's Delight: Adjust the nutrition and saturation of cake slices. Also applies to eating vanilla cake.
- Penchant: Assign enchantments to tiers with configurable XP costs and book requirements, count only unique enchantments in chiseled bookshelves towards book requirements, require spending XP at an enchanting table to apply enchantment level-ups earned through use, and progress enchantments on armor and weapons by killing hostile mobs (and on Farmer's Delight knives by killing animals), set flat enchantment level-up cost factors for armor (`#c:armors`) and other items so level-up costs don't depend on item durability, and replace enchanted books added to loot tables by Penchant's loot rework with random enchanted books when their enchantment is disabled for loot by Enchantment Disabler.
- CliffTree: Remove leftover jigsaw blocks with no template pool from shipwreck structures, which cause log warnings when shipwrecks generate.
- CliffTree + Serene Seasons: Add CliffTree biomes to Serene Seasons biome tags, so CliffTree rivers, oceans, shores and caves have no seasons, hot biomes use tropical seasons, and the bog changes color less, matching their vanilla counterparts.
- Enderscape: Add Stun Burst enchanted books to end city chests, with a configurable chance.
- Chalk: Only add chalk loot to village chests.

Client features:
- Shader presets: If Iris is installed and shader preset files are provided, creates shader presets that can be switched from the Sodium video settings.
- Disable LambdaBetterGrass layers.
- Remove splash texts added by mods.
- JEI: Show example recipes for special crafting recipes from Reliable Nametags, Trailier Tales, Enderscape and Farmer's Delight, and a cauldron filling category for Toil and Trouble.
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
    - Removes mob drops which most resource farms rely on. Also covers Variants & Ventures, Embers and Icicles, Deeper Delvings and Trailier Tales mobs.
    - Increases mob loot drop chances and quantities across the board.
    - Reduces the amount of iron and gold required in recipes using them.
    - Increases the amount of quartz dropped from quartz ore.
    - Prevents using wool, blaze rods, and dried kelp blocks as fuel.
    - If Rewithered is present, matches wither skeleton wither arrow drops to stray and bogged tipped arrow drops.
- Affogato Recipe Additions:
    - Allows crafting crying obsidian by combining obsidian and a ghast tear.
    - Allows crafting glowstone dust by combining redstone and blaze powder.
    - If Farmer's Delight is present, replaces the cake recipe with one using milk bottles, sugar, sweet berries, an egg, pie crust and apple cider.
- Affogato Wandering Trader Trades: 
    - Replaces wandering trader trades with custom trades.
- Affogato Language Overrides (client config):
    - Replaces certain item names and item descriptions.
