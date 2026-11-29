package me.pajic.affogatocore.integration.jei;

import me.pajic.affogatocore.AffogatoCore;
import me.pajic.affogatocore.AffogatoCoreClient;
import me.pajic.affogatocore.CompatFlags;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.NotNull;

public class AffogatoJeiPlugin implements IModPlugin {

    @Override
    public @NotNull Identifier getPluginUid() {
        return AffogatoCore.id("jei");
    }

    private static boolean enabled() {
        return AffogatoCoreClient.CONFIG.jeiMissingRecipes.get();
    }

    @Override
    public void registerCategories(@NotNull IRecipeCategoryRegistration registration) {
        if (enabled() && CompatFlags.TOIL_AND_TROUBLE_LOADED) {
            registration.addRecipeCategories(new CauldronInsertingCategory(registration.getJeiHelpers().getGuiHelper()));
        }
    }

    @Override
    public void registerRecipes(@NotNull IRecipeRegistration registration) {
        if (!enabled()) return;
        registration.addRecipes(RecipeTypes.CRAFTING, CraftingExamples.build());
        if (CompatFlags.TOIL_AND_TROUBLE_LOADED) {
            registration.addRecipes(CauldronInsertingCategory.TYPE, CauldronInsertingCategory.recipes());
        }
    }

    @Override
    public void registerRecipeCatalysts(@NotNull IRecipeCatalystRegistration registration) {
        if (enabled() && CompatFlags.TOIL_AND_TROUBLE_LOADED) {
            registration.addCraftingStation(CauldronInsertingCategory.TYPE, Items.CAULDRON);
        }
    }
}
