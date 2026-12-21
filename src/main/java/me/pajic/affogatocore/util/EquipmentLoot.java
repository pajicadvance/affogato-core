package me.pajic.affogatocore.util;

import me.pajic.affogatocore.mixin.gameplay.LootContextAccessor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

public class EquipmentLoot {
    private static final Identifier GUARD_EQUIPMENT = Identifier.fromNamespaceAndPath("guardvillagers", "slot");

    public static boolean isEquipment(LootContext context) {
        for (LootContext.VisitedEntry<?> entry : ((LootContextAccessor) context).ac$getVisitedElements()) {
            if (entry.value() instanceof LootTable table && isEquipment(table.getParamSet())) return true;
        }
        return false;
    }

    private static boolean isEquipment(ContextKeySet paramSet) {
        return paramSet == LootContextParamSets.EQUIPMENT || GUARD_EQUIPMENT.equals(BuiltInRegistries.CONTEXT_KEY_SET.getKey(paramSet));
    }
}
