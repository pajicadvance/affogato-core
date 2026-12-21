package me.pajic.affogatocore.pack;

import me.pajic.affogatocore.AffogatoCore;
import me.pajic.affogatocore.CompatFlags;

public class ModDataPacks {

    public static void init() {
        if (AffogatoCore.CONFIG.packs.earlyGameExtension.get()) {
            PackUtil.registerPersistentPack("early_game_extension/vanilla", "Early game extension");
            if (CompatFlags.FD_LOADED) PackUtil.registerPersistentPack(
                    "early_game_extension/fd", "Early game extension - Farmer's Delight integration"
            );
        }
        if (AffogatoCore.CONFIG.packs.recipeAdditions.get()) {
            PackUtil.registerPersistentPack("recipe_additions/vanilla", "Recipe additions");
            if (CompatFlags.FD_LOADED) PackUtil.registerPersistentPack(
                    "recipe_additions/fd", "Recipe additions - Farmer's Delight integration"
            );
        }
        if (AffogatoCore.CONFIG.packs.antiFarmPack.get()) {
            PackUtil.registerPersistentPack("anti_farm/vanilla", "Anti-farm pack");
            if (CompatFlags.DEEPER_DELVINGS_LOADED) PackUtil.registerPersistentPack(
                    "anti_farm/deeper_delvings", "Anti-farm pack - Deeper Delvings integration"
            );
        }
        if (AffogatoCore.CONFIG.packs.villagerTradeRebalance.get()) {
            PackUtil.registerPersistentPack("villager_trades/vanilla", "Villager trade rebalance");
            if (CompatFlags.FD_LOADED) PackUtil.registerPersistentPack(
                    "villager_trades/fd", "Villager trade rebalance - Farmer's Delight integration"
            );
        }
        if (AffogatoCore.CONFIG.packs.structureShulkerBoxReplacement.get() && CompatFlags.DEEPER_DELVINGS_LOADED) {
            PackUtil.registerPersistentPack("structure_shulker_boxes", "Structure shulker box replacement");
        }
    }
}
