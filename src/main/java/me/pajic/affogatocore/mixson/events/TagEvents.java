package me.pajic.affogatocore.mixson.events;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import me.pajic.affogatocore.AffogatoCore;
import me.pajic.affogatocore.CompatFlags;
import me.pajic.affogatocore.mixson.MixsonHelper;

import java.util.List;
import java.util.Set;

public class TagEvents {

    private static final List<String> EARLY_GAME_DISABLED_TOOLS = List.of(
            "minecraft:stone_pickaxe",
            "minecraft:stone_shovel",
            "minecraft:stone_sword",
            "minecraft:stone_axe",
            "minecraft:stone_hoe",
            "minecraft:stone_spear",
            "minecraft:wooden_pickaxe",
            "minecraft:wooden_shovel",
            "minecraft:wooden_sword",
            "minecraft:wooden_axe",
            "minecraft:wooden_hoe",
            "minecraft:wooden_spear"
    );

    public static void register() {
        if (AffogatoCore.CONFIG.packs.earlyGameExtension.get()) MixsonHelper.registerSingleJson(
                "Allow mining copper ore with flint tools",
                "minecraft:tags/block/needs_stone_tool",
                context -> {
                    JsonArray values = context.getFile().getAsJsonObject().getAsJsonArray("values");
                    values.remove(new JsonPrimitive("minecraft:copper_ore"));
                }
        );
        if (AffogatoCore.CONFIG.misc.moreStoneTypesInStoneCraftingRecipes.get()) MixsonHelper.registerMultiJson(
                "Add more stone types to stone crafting recipes",
                Set.of("minecraft:tags/item/stone_crafting_materials", "minecraft:tags/item/stone_tool_materials"),
                context -> {
                    JsonArray values = context.getFile().getAsJsonObject().getAsJsonArray("values");
                    values.add("minecraft:andesite");
                    values.add("minecraft:granite");
                    values.add("minecraft:diorite");
                    values.add("minecraft:tuff");
                }
        );
        if (AffogatoCore.CONFIG.misc.ironMinesObsidian.get()) {
            MixsonHelper.registerSingleJson(
                    "Allow mining obsidian with iron tools",
                    "minecraft:tags/block/needs_iron_tool",
                    context -> {
                        JsonArray values = context.getFile().getAsJsonObject().getAsJsonArray("values");
                        values.add("minecraft:obsidian");
                        values.add("minecraft:crying_obsidian");
                        values.add("minecraft:respawn_anchor");
                    }
            );
            MixsonHelper.registerSingleJson(
                    "Allow mining obsidian with iron tools",
                    "minecraft:tags/block/needs_diamond_tool",
                    context -> {
                        JsonArray values = context.getFile().getAsJsonObject().getAsJsonArray("values");
                        values.remove(new JsonPrimitive("minecraft:obsidian"));
                        values.remove(new JsonPrimitive("minecraft:crying_obsidian"));
                        values.remove(new JsonPrimitive("minecraft:respawn_anchor"));
                    }
            );
        }
        MixsonHelper.registerSingleJson(
                "Hide disabled items from recipe viewers",
                "c:tags/item/hidden_from_recipe_viewers",
                context -> {
                    if (AffogatoCore.CONFIG.packs.earlyGameExtension.get()) EARLY_GAME_DISABLED_TOOLS.forEach(s -> {
                        JsonObject o = new JsonObject();
                        o.addProperty("id", s);
                        o.addProperty("required", false);
                        context.getFile().getAsJsonObject().getAsJsonArray("values").add(o);
                    });
                }
        );
        if (CompatFlags.CLIFFTREE_LOADED && CompatFlags.SERENE_SEASONS_LOADED && AffogatoCore.CONFIG.modIntegration.clifftreeSereneSeasonsBiomeTags.get()) {
            addOptionalEntries("Exclude CliffTree biomes from seasons", "sereneseasons:tags/worldgen/biome/blacklisted_biomes", CLIFFTREE_SEASONLESS_BIOMES);
            addOptionalEntries("Add CliffTree biomes to tropical seasons", "sereneseasons:tags/worldgen/biome/tropical_biomes", CLIFFTREE_TROPICAL_BIOMES);
            addOptionalEntries("Add CliffTree biomes to lesser seasonal color change", "sereneseasons:tags/worldgen/biome/lesser_color_change_biomes", CLIFFTREE_LESSER_COLOR_CHANGE_BIOMES);
        }
        if (CompatFlags.DNT_LOADED && CompatFlags.PENCHANT_LOADED && AffogatoCore.CONFIG.modIntegration.dntPenchantEnchantmentTags.get()) {
            addOptionalEntries("Add Dungeons and Taverns enchantments to Penchant unique enchantments", "penchant:tags/enchantment/unique", DNT_UNIQUE_ENCHANTMENTS);
            addOptionalEntries("Add Dungeons and Taverns curses to curse enchantments", "minecraft:tags/enchantment/curse", DNT_CURSE_ENCHANTMENTS);
        }
    }

    private static void addOptionalEntries(String eventName, String target, List<String> entries) {
        MixsonHelper.registerSingleJson(
                eventName,
                target,
                context -> entries.forEach(s -> {
                    JsonObject o = new JsonObject();
                    o.addProperty("id", s);
                    o.addProperty("required", false);
                    context.getFile().getAsJsonObject().getAsJsonArray("values").add(o);
                })
        );
    }

    private static final List<String> CLIFFTREE_SEASONLESS_BIOMES = List.of(
            "clifftree:cold_river",
            "clifftree:dusty_river",
            "clifftree:warm_river",
            "clifftree:tropical_river",
            "clifftree:stone_ocean",
            "clifftree:kelp_forest",
            "clifftree:granite_shore",
            "clifftree:diorite_shore",
            "clifftree:gravelly_beach",
            "clifftree:tropical_beach",
            "clifftree:caves",
            "clifftree:cold_caves",
            "clifftree:dirt_caves",
            "clifftree:lukewarm_caves",
            "clifftree:warm_caves",
            "clifftree:mushroom_caves",
            "clifftree:pale_grotto"
    );

    private static final List<String> CLIFFTREE_TROPICAL_BIOMES = List.of(
            "clifftree:desert_cliff",
            "clifftree:oasis",
            "clifftree:shrubland",
            "clifftree:coniferous_badlands",
            "clifftree:inferno"
    );

    private static final List<String> CLIFFTREE_LESSER_COLOR_CHANGE_BIOMES = List.of(
            "clifftree:bog"
    );

    private static final List<String> DNT_UNIQUE_ENCHANTMENTS = List.of(
            "nova_structures:aerials_bane",
            "nova_structures:antidote",
            "nova_structures:ghasted",
            "nova_structures:gravity",
            "nova_structures:hydro_veil",
            "nova_structures:illagers_bane",
            "nova_structures:outreach",
            "nova_structures:spiteful",
            "nova_structures:swift_soar",
            "nova_structures:wither_coated"
    );

    private static final List<String> DNT_CURSE_ENCHANTMENTS = List.of(
            "nova_structures:conductivity_curse"
    );
}
