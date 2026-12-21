package me.pajic.affogatocore;

import me.fzzyhmstrs.fzzy_config.api.ConfigApiJava;
import me.pajic.affogatocore.config.ModConfig;
import me.pajic.affogatocore.config.Preset;
import me.pajic.affogatocore.harvest.RightClickHarvest;
import me.pajic.affogatocore.pack.ModDataPacks;
import me.pajic.affogatocore.item.ItemStatModifications;
import me.pajic.affogatocore.item.ModItems;
import me.pajic.affogatocore.mixson.MixsonInitializer;
import me.pajic.affogatocore.performance.ModTicketTypes;
import me.pajic.affogatocore.recipe.ExampleCraftingRecipe;
import me.pajic.affogatocore.villager.VillagerWeddings;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AffogatoCore implements ModInitializer {

    public static final String MOD_ID = "affogatocore";
    public static ModConfig CONFIG = ConfigApiJava.registerAndLoadConfig(ModConfig::new);
    public static final Logger LOGGER = LoggerFactory.getLogger("Affogato Core");
    public static final boolean DEV = FabricLoader.getInstance().isDevelopmentEnvironment();

    @Override
    public void onInitialize() {
        MixsonInitializer.init();
        ModItems.init();
        ModDataPacks.init();
        ItemStatModifications.init();
        RightClickHarvest.init();
        VillagerWeddings.init();
        ModTicketTypes.init();
        Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, id("example_crafting"), ExampleCraftingRecipe.SERIALIZER);
        if (Preset.detect(CONFIG)) CONFIG.save();
        CONFIG.preset.listenToEntry(presetEntry -> Preset.apply(presetEntry.get()));
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
