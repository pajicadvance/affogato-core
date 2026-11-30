package me.pajic.affogatocore.mixin.integration.chalk;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import me.pajic.affogatocore.AffogatoCore;
import net.fabricmc.fabric.api.loot.v3.LootTableSource;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@IfModLoaded("chalk")
@Pseudo
@Mixin(targets = "io.github.mortuusars.chalk.fabric.ChalkFabric", remap = false)
public class ChalkFabricMixin {

    @WrapMethod(method = "modifyLoot(Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/world/level/storage/loot/LootTable$Builder;Lnet/fabricmc/fabric/api/loot/v3/LootTableSource;Lnet/minecraft/core/HolderLookup$Provider;)V")
    private static void villageLootOnly(ResourceKey<LootTable> key, LootTable.Builder builder, LootTableSource source, HolderLookup.Provider registries, Operation<Void> original) {
        if (
                AffogatoCore.CONFIG.modIntegration.chalkVillageLootOnly.get() &&
                !key.equals(BuiltInLootTables.VILLAGE_CARTOGRAPHER) &&
                !key.equals(BuiltInLootTables.VILLAGE_MASON) &&
                !key.equals(BuiltInLootTables.VILLAGE_PLAINS_HOUSE) &&
                !key.equals(BuiltInLootTables.VILLAGE_SAVANNA_HOUSE)
        ) return;
        original.call(key, builder, source, registries);
    }
}
