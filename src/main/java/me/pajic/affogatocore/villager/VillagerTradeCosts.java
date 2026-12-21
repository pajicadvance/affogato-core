package me.pajic.affogatocore.villager;

import me.pajic.affogatocore.AffogatoCore;
import me.pajic.affogatocore.tag.ModTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import org.jetbrains.annotations.NotNull;

public class VillagerTradeCosts {

    public static @NotNull ItemCost adjustCost(@NotNull ItemCost cost, @NotNull ItemStack result) {
        if (cost.count() < 1) return cost;
        double multiplier = multiplier(cost.itemStack(), result);
        if (multiplier == 1) return cost;
        int count = Math.clamp((int) Math.round(cost.count() * multiplier), 1, cost.item().value().getDefaultMaxStackSize());
        return new ItemCost(cost.item(), count, cost.components());
    }

    private static double multiplier(ItemStack wants, ItemStack result) {
        if (wants.is(Items.EMERALD)) {
            if (result.is(Items.ENCHANTED_BOOK) || result.isEnchanted()) {
                return AffogatoCore.CONFIG.misc.enchantedTradeCostMultiplier.get();
            }
            if (result.is(ModTags.VILLAGER_TRADE_GEAR)) {
                return AffogatoCore.CONFIG.misc.gearTradeCostMultiplier.get();
            }
        } else if (result.is(Items.EMERALD) && wants.is(ModTags.VILLAGER_TRADE_PRODUCE)) {
            return AffogatoCore.CONFIG.misc.produceTradeCostMultiplier.get();
        }
        return 1;
    }
}
