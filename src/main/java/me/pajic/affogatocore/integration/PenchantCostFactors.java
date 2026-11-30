package me.pajic.affogatocore.integration;

import archives.tater.penchant.registry.PenchantComponents;
import me.pajic.affogatocore.AffogatoCore;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

import java.util.HashSet;
import java.util.Set;

public class PenchantCostFactors {

    private static final TagKey<Item> ARMORS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "armors"));

    public static void init() {
        DefaultItemComponentEvents.MODIFY.register(context -> {
            int factor = AffogatoCore.CONFIG.modIntegration.penchantProgressCostFactor.get();
            int armorFactor = AffogatoCore.CONFIG.modIntegration.penchantArmorProgressCostFactor.get();
            if (factor <= 0 && armorFactor <= 0) return;
            Set<Item> armors = new HashSet<>();
            boolean[] resolved = {false};
            context.modify(_ -> true, (builder, registries, item) -> {
                Integer maxDamage = builder.get(DataComponents.MAX_DAMAGE);
                if ((maxDamage == null || maxDamage <= 0) && builder.get(DataComponents.ENCHANTABLE) == null) return;
                if (!resolved[0]) {
                    resolveArmors(registries, armors);
                    resolved[0] = true;
                }
                int used = armors.contains(item) && armorFactor > 0 ? armorFactor : factor;
                if (used <= 0) return;
                builder.set(PenchantComponents.ENCHANTMENT_PROGRESS_COST_FACTOR, used);
            });
        });
    }

    private static void resolveArmors(HolderLookup.Provider registries, Set<Item> armors) {
        registries.lookupOrThrow(Registries.ITEM).get(ARMORS).ifPresent(tag -> tag.forEach(holder -> armors.add(holder.value())));
    }
}
