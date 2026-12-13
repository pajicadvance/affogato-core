package me.pajic.affogatocore.mixson.events;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import me.pajic.affogatocore.AffogatoCore;
import me.pajic.affogatocore.CompatFlags;
import me.pajic.affogatocore.mixson.MixsonHelper;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class RecipeEvents {

    private static final List<String> EARLY_GAME_DISABLED_TOOLS = List.of(
            "minecraft:recipe/stone_pickaxe",
            "minecraft:recipe/stone_shovel",
            "minecraft:recipe/stone_sword",
            "minecraft:recipe/stone_axe",
            "minecraft:recipe/stone_hoe",
            "minecraft:recipe/stone_spear",
            "minecraft:recipe/wooden_pickaxe",
            "minecraft:recipe/wooden_shovel",
            "minecraft:recipe/wooden_sword",
            "minecraft:recipe/wooden_axe",
            "minecraft:recipe/wooden_hoe",
            "minecraft:recipe/wooden_spear"
    );

    private static final Set<String> COOKING_TYPES = Set.of(
            "minecraft:campfire_cooking",
            "minecraft:smoking"
    );

    private static @Nullable Double swappedXp(JsonObject file) {
        Map<String, ? extends Double> byResult = AffogatoCore.CONFIG.experience.recipeXpSwapByResult.get();
        String resultItem = file.getAsJsonObject("result").getAsJsonPrimitive("id").getAsString();
        if (byResult.containsKey(resultItem)) return byResult.get(resultItem);
        JsonElement input = file.get("ingredient");
        if (input == null || input.isJsonArray()) return null;
        return AffogatoCore.CONFIG.experience.recipeXpSwapByInput.get().get(input.getAsString());
    }

    public static void register() {
        MixsonHelper.registerMultiJson(
                "Modify smelting and blasting recipe XP rewards",
                index -> index.id().getPath().startsWith("recipe/") && !index.id().getNamespace().equals("emi"),
                context -> {
                    JsonObject file = context.getFile().getAsJsonObject();
                    if (!file.has("type")) return;
                    String type = file.getAsJsonPrimitive("type").getAsString();
                    if (type.equals("minecraft:smelting") || type.equals("minecraft:blasting")) {
                        Double swappedXp = swappedXp(file);
                        if (swappedXp != null) {
                            file.addProperty("experience", swappedXp);
                            return;
                        }
                    } else if (!COOKING_TYPES.contains(type)) return;
                    if (AffogatoCore.CONFIG.experience.noCookingRecipeXp.get()) file.remove("experience");
                }
        );
        EARLY_GAME_DISABLED_TOOLS.forEach(s -> MixsonHelper.registerSingleJson(
                "Remove recipes",
                s,
                context -> {
                    if (AffogatoCore.CONFIG.packs.earlyGameExtension.get())
                        context.markForDeletion(true);
                }
        ));
        if (CompatFlags.FD_LOADED) {
            MixsonHelper.registerSingleJson(
                    "Modify cooking pot recipe",
                    "farmersdelight:recipe/cooking_pot",
                    context -> {
                        if (AffogatoCore.CONFIG.packs.earlyGameExtension.get())
                            context.getFile().getAsJsonObject()
                                    .getAsJsonObject("key")
                                    .addProperty("S", "#minecraft:shovels");
                    }
            );
            MixsonHelper.registerMultiJson(
                    "Remove recipes",
                    Set.of("farmersdelight:recipe/cutting/gravel"),
                    context -> {
                        if (AffogatoCore.CONFIG.packs.earlyGameExtension.get())
                            context.markForDeletion(true);
                    }
            );
        }
        MixsonHelper.registerMultiJson(
                "Remove recipes",
                Set.of(
                        "minecraft:recipe/cake",
                        "farmersdelight:recipe/cake_from_milk_bottle"
                ),
                context -> {
                    if (AffogatoCore.CONFIG.packs.recipeAdditions.get() && CompatFlags.FD_LOADED)
                        context.markForDeletion(true);
                }
        );
        MixsonHelper.registerMultiJson(
                "Modify night vision brewing recipes",
                index -> index.id().getPath().startsWith("recipe/brewing/"),
                context -> {
                    if (AffogatoCore.CONFIG.misc.nightVisionNuke.get()) {
                        JsonObject file = context.getFile().getAsJsonObject();
                        if (file.getAsJsonPrimitive("type").getAsString().equals("minecraft:brewing")) {
                            JsonObject input = file.getAsJsonObject("input");
                            if (input.has("potion_contents")) {
                                JsonElement potions = input.getAsJsonObject("potion_contents").get("potions");
                                if (potions.isJsonPrimitive()) {
                                    if (potions.getAsString().equals("minecraft:night_vision")) {
                                        context.markForDeletion(true);
                                        return;
                                    }
                                } else {
                                    potions.getAsJsonArray().remove(new JsonPrimitive("minecraft:night_vision"));
                                    if (potions.getAsJsonArray().isEmpty()) {
                                        context.markForDeletion(true);
                                        return;
                                    }
                                }
                            }
                            JsonElement output = file.get("output");
                            if (output.isJsonObject()) {
                                JsonObject outputObj = output.getAsJsonObject();
                                if (outputObj.has("components")) {
                                    JsonObject components = outputObj.getAsJsonObject("components");
                                    if (components.has("minecraft:potion_contents")) {
                                        JsonObject potionContents = components.getAsJsonObject("minecraft:potion_contents");
                                        if (potionContents.getAsJsonPrimitive("potion").getAsString().equals("minecraft:night_vision")) {
                                            potionContents.addProperty("potion", "minecraft:invisibility");
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
        );
        if (CompatFlags.TOIL_AND_TROUBLE_LOADED) {
            MixsonHelper.registerMultiJson(
                    "Remove night vision recipes",
                    Set.of(
                            "toil_and_trouble:recipe/brewing/night_vision",
                            "toil_and_trouble:recipe/brewing/long_night_vision"
                    ),
                    context -> {
                        if (AffogatoCore.CONFIG.misc.nightVisionNuke.get())
                            context.markForDeletion(true);
                    }
            );
            MixsonHelper.registerSingleJson(
                    "Modify invisibility recipe",
                    "toil_and_trouble:recipe/brewing/invisibility",
                    context -> {
                        if (AffogatoCore.CONFIG.misc.nightVisionNuke.get()) {
                            JsonObject file = context.getFile().getAsJsonObject();
                            file.addProperty("reagent", "minecraft:golden_carrot");
                            file.addProperty("potion", "minecraft:awkward");
                        }
                    }
            );
        }
    }
}
