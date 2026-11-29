package me.pajic.affogatocore.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class ExampleCraftingRecipe implements CraftingRecipe {

    public static final MapCodec<ExampleCraftingRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ItemStackTemplate.CODEC.listOf().fieldOf("inputs").forGetter(recipe -> recipe.inputs),
            ItemStackTemplate.CODEC.fieldOf("output").forGetter(recipe -> recipe.output)
    ).apply(instance, ExampleCraftingRecipe::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, ExampleCraftingRecipe> STREAM_CODEC = StreamCodec.composite(
            ItemStackTemplate.STREAM_CODEC.apply(ByteBufCodecs.list()), recipe -> recipe.inputs,
            ItemStackTemplate.STREAM_CODEC, recipe -> recipe.output,
            ExampleCraftingRecipe::new
    );
    public static final RecipeSerializer<ExampleCraftingRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    private final List<ItemStackTemplate> inputs;
    private final ItemStackTemplate output;

    public ExampleCraftingRecipe(List<ItemStackTemplate> inputs, ItemStackTemplate output) {
        this.inputs = List.copyOf(inputs);
        this.output = output;
    }

    public static ExampleCraftingRecipe of(List<ItemStack> inputs, ItemStack output) {
        return new ExampleCraftingRecipe(
                inputs.stream().map(ItemStackTemplate::fromNonEmptyStack).toList(),
                ItemStackTemplate.fromNonEmptyStack(output)
        );
    }

    @Override
    public boolean matches(@NotNull CraftingInput input, @NotNull Level level) {
        return false;
    }

    @Override
    public @NotNull ItemStack assemble(@NotNull CraftingInput input) {
        return output.create();
    }

    @Override
    public @NotNull List<RecipeDisplay> display() {
        return List.of(new ShapelessCraftingRecipeDisplay(
                inputs.stream().<SlotDisplay>map(SlotDisplay.ItemStackSlotDisplay::new).toList(),
                new SlotDisplay.ItemStackSlotDisplay(output),
                new SlotDisplay.ItemSlotDisplay(Items.CRAFTING_TABLE)
        ));
    }

    @Override
    public boolean isSpecial() {
        return false;
    }

    @Override
    public boolean showNotification() {
        return false;
    }

    @Override
    public @NotNull String group() {
        return "";
    }

    @Override
    public @NotNull CraftingBookCategory category() {
        return CraftingBookCategory.MISC;
    }

    @Override
    public @NotNull PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }

    @Override
    public @NotNull RecipeSerializer<ExampleCraftingRecipe> getSerializer() {
        return SERIALIZER;
    }
}
