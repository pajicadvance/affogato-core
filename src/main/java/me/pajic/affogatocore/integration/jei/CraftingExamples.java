package me.pajic.affogatocore.integration.jei;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import me.pajic.affogatocore.AffogatoCore;
import me.pajic.affogatocore.CompatFlags;
import me.pajic.affogatocore.recipe.ExampleCraftingRecipe;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import vectorwing.farmersdelight.common.crafting.CookingPotRecipe;
import vectorwing.farmersdelight.common.item.component.ItemStackWrapper;
import vectorwing.farmersdelight.common.registry.ModDataComponents;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CraftingExamples {

    private final Level level;
    private final List<RecipeHolder<CraftingRecipe>> recipes = new ArrayList<>();

    private CraftingExamples(Level level) {
        this.level = level;
    }

    public static List<RecipeHolder<CraftingRecipe>> build() {
        Level level = Minecraft.getInstance().level;
        if (level == null) return List.of();
        CraftingExamples examples = new CraftingExamples(level);
        examples.safely("rename_item", examples::renameItem);
        examples.safely("sherd_copy", examples::sherdCopy);
        examples.safely("mirror_dying", examples::mirrorDying);
        examples.safely("tool_fueling", examples::toolFueling);
        examples.safely("food_serving", examples::foodServing);
        return examples.recipes;
    }

    private void safely(String name, Runnable builder) {
        try {
            builder.run();
        } catch (Throwable t) {
            AffogatoCore.LOGGER.warn("Unable to create JEI examples for {}", name, t);
        }
    }

    private void renameItem() {
        recipe("reliablenametags:rename_item", "{}").ifPresent(recipe -> {
            ItemStack nameTag = new ItemStack(Items.NAME_TAG);
            nameTag.set(DataComponents.CUSTOM_NAME, Component.translatable("item.minecraft.name_tag"));
            add("rename_item", recipe, List.of(nameTag, new ItemStack(Items.IRON_SWORD)));
        });
    }

    private void sherdCopy() {
        recipe("trailiertales:crafting_sherd_copy", "{\"material\": \"minecraft:bricks\", \"sherd\": \"#minecraft:decorated_pot_sherds\"}").ifPresent(recipe -> {
            for (Item sherd : tagItems("minecraft:decorated_pot_sherds")) {
                add("sherd_copy/" + BuiltInRegistries.ITEM.getKey(sherd).getPath(), recipe, List.of(new ItemStack(Items.BRICKS), new ItemStack(sherd)));
            }
        });
    }

    private void mirrorDying() {
        recipe("enderscape:mirror_dying", "{}").ifPresent(recipe -> {
            ItemStack mirror = stack("enderscape:mirror");
            for (DyeColor color : DyeColor.values()) {
                Item dye = BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace(color.getSerializedName() + "_dye"));
                add("mirror_dying/" + color.getSerializedName(), recipe, List.of(mirror.copy(), new ItemStack(dye)));
            }
        });
    }

    @SuppressWarnings("unchecked")
    private void toolFueling() {
        Optional<CraftingRecipe> recipe = recipe("enderscape:tool_fueling", "{}");
        DataComponentType<?> fueledTool = BuiltInRegistries.DATA_COMPONENT_TYPE.getValue(Identifier.parse("enderscape:fueled_tool"));
        DataComponentType<?> currentFuel = BuiltInRegistries.DATA_COMPONENT_TYPE.getValue(Identifier.parse("enderscape:current_fuel"));
        if (recipe.isEmpty() || fueledTool == null || currentFuel == null) return;
        List<Item> fuels = new ArrayList<>(tagItems("enderscape:nebulite_tool_fuels"));
        fuels.addAll(tagItems("enderscape:end_haven_core_fuels"));
        for (Item item : BuiltInRegistries.ITEM) {
            if (!item.components().has(fueledTool)) continue;
            ItemStack tool = new ItemStack(item);
            tool.set((DataComponentType<Integer>) currentFuel, 0);
            for (Item fuel : fuels) {
                add("tool_fueling/" + BuiltInRegistries.ITEM.getKey(item).getPath() + "/" + BuiltInRegistries.ITEM.getKey(fuel).getPath(), recipe.get(), List.of(tool.copy(), new ItemStack(fuel)));
            }
        }
    }

    private void foodServing() {
        if (!CompatFlags.FD_LOADED) return;
        recipe("farmersdelight:food_serving", "{}").ifPresent(recipe -> {
            for (RecipeHolder<CookingPotRecipe> holder : level.recipeAccess().getSynchronizedRecipes().getAllOfType(ModRecipeTypes.COOKING.get())) {
                CookingPotRecipe cooking = holder.value();
                ItemStackTemplate mealTemplate = cooking.result();
                ItemStackTemplate containerTemplate = cooking.containerOverride().orElse(cooking.container());
                if (mealTemplate == null || containerTemplate == null) continue;
                ItemStack meal = mealTemplate.create();
                ItemStack container = containerTemplate.create();
                if (meal.isEmpty() || container.isEmpty()) continue;
                ItemStack pot = stack("farmersdelight:cooking_pot");
                pot.set(ModDataComponents.MEAL.get(), new ItemStackWrapper(meal.copyWithCount(meal.getMaxStackSize())));
                pot.set(ModDataComponents.CONTAINER.get(), new ItemStackWrapper(container.copyWithCount(1)));
                add("food_serving/" + holder.id().identifier().getPath(), recipe, List.of(pot, container.copyWithCount(1)));
            }
        });
    }

    private void add(String name, CraftingRecipe recipe, List<ItemStack> inputs) {
        if (inputs.stream().anyMatch(ItemStack::isEmpty)) return;
        ItemStack output = ItemStack.EMPTY;
        try {
            CraftingInput input = CraftingInput.of(inputs.size(), 1, inputs.stream().map(ItemStack::copy).toList());
            if (recipe.matches(input, level)) output = recipe.assemble(input);
        } catch (Throwable t) {
            AffogatoCore.LOGGER.debug("Unable to create JEI example {}: {}", name, t.getMessage());
        }
        if (output.isEmpty()) return;
        recipes.add(new RecipeHolder<>(
                ResourceKey.create(Registries.RECIPE, AffogatoCore.id("jei_example/" + name)),
                ExampleCraftingRecipe.of(inputs, output)
        ));
    }

    private Optional<CraftingRecipe> recipe(String serializerId, String json) {
        RecipeSerializer<?> serializer = BuiltInRegistries.RECIPE_SERIALIZER.getValue(Identifier.parse(serializerId));
        if (serializer == null) return Optional.empty();
        JsonObject object = JsonParser.parseString(json).getAsJsonObject();
        object.addProperty("type", serializerId);
        Optional<? extends Recipe<?>> recipe = serializer.codec().codec()
                .parse(RegistryOps.create(JsonOps.INSTANCE, level.registryAccess()), object)
                .result();
        return recipe.filter(CraftingRecipe.class::isInstance).map(CraftingRecipe.class::cast);
    }

    private static ItemStack stack(String id) {
        return BuiltInRegistries.ITEM.getOptional(Identifier.parse(id)).map(ItemStack::new).orElse(ItemStack.EMPTY);
    }

    private static List<Item> tagItems(String tag) {
        List<Item> items = new ArrayList<>();
        BuiltInRegistries.ITEM.getTagOrEmpty(TagKey.create(Registries.ITEM, Identifier.parse(tag))).forEach(holder -> items.add(holder.value()));
        return items;
    }
}
