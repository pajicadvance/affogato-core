package me.pajic.affogatocore.integration.jei;

import cc.cassian.cauldrons.core.CauldronContents;
import cc.cassian.cauldrons.core.CauldronModRecipes;
import cc.cassian.cauldrons.recipe.InsertingRecipe;
import cc.cassian.cauldrons.registry.CauldronModItems;
import me.pajic.affogatocore.AffogatoCore;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class CauldronInsertingCategory implements IRecipeCategory<InsertingRecipe> {

    public static final IRecipeType<InsertingRecipe> TYPE = IRecipeType.create(AffogatoCore.id("cauldron_inserting"), InsertingRecipe.class);

    private final IDrawable icon;

    public CauldronInsertingCategory(IGuiHelper guiHelper) {
        icon = guiHelper.createDrawableItemLike(Items.CAULDRON);
    }

    public static List<InsertingRecipe> recipes() {
        Level level = Minecraft.getInstance().level;
        if (level == null) return List.of();
        return level.recipeAccess().getSynchronizedRecipes().getAllOfType(CauldronModRecipes.INSERTING)
                .stream()
                .map(RecipeHolder::value)
                .toList();
    }

    @Override
    public @NotNull IRecipeType<InsertingRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public @NotNull Component getTitle() {
        return Component.translatable("jei.affogatocore.cauldron_inserting");
    }

    @Override
    public int getWidth() {
        return 116;
    }

    @Override
    public int getHeight() {
        return 38;
    }

    @Override
    public @NotNull IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(@NotNull IRecipeLayoutBuilder builder, @NotNull InsertingRecipe recipe, @NotNull IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 1, 1)
                .setStandardSlotBackground()
                .add(recipe.getReagent());
        addContents(builder, RecipeIngredientRole.INPUT, 21, recipe.getPotion(), false);
        builder.addSlot(RecipeIngredientRole.OUTPUT, 77, 1)
                .setOutputSlotBackground()
                .add(recipe.getResultItem());
        addContents(builder, RecipeIngredientRole.OUTPUT, 97, recipe.getResultContents(), true);
    }

    private static void addContents(IRecipeLayoutBuilder builder, RecipeIngredientRole role, int x, CauldronContents contents, boolean output) {
        boolean empty = contents.id().equals(CauldronContents.EMPTY.id()) || contents.id().equals(Identifier.withDefaultNamespace("air"));
        ItemStack stack = empty ? new ItemStack(Items.CAULDRON) : CauldronContents.createItemStack(CauldronModItems.CAULDRON_CONTENTS, contents);
        var slot = builder.addSlot(empty ? RecipeIngredientRole.RENDER_ONLY : role, x, 1).add(stack);
        if (output) slot.setOutputSlotBackground();
        else slot.setStandardSlotBackground();
    }

    @Override
    public void createRecipeExtras(@NotNull IRecipeExtrasBuilder builder, @NotNull InsertingRecipe recipe, @NotNull IFocusGroup focuses) {
        builder.addRecipeArrowWidget().setPosition(45, 2);
        int amount = recipe.getAmount();
        builder.addText(Component.translatable("jei.affogatocore.cauldron_inserting.amount", (amount > 0 ? "+" : "") + amount), getWidth(), 12)
                .setPosition(0, 26)
                .setColor(0xFF808080);
    }
}
