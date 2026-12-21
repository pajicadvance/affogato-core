package me.pajic.affogatocore.gametest;

import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedDouble;
import me.pajic.affogatocore.AffogatoCore;
import me.pajic.affogatocore.CompatFlags;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import java.util.List;
import java.util.Optional;

public class VillagerTradeGameTests {

    private static final List<String> WOODS = List.of(
            "spruce", "birch", "dark_oak", "pale_oak", "jungle", "acacia", "mangrove", "cherry", "poplar"
    );

    @GameTest
    public void gearAndProduceCostsAreMultiplied(GameTestHelper helper) {
        withMultipliers(3.0, 2.0, 2.0, () -> {
            LootContext context = context(helper);
            assertCost(helper, offer(helper, context, "minecraft:armorer/1/emerald_iron_chestplate"), 18);
            assertCost(helper, offer(helper, context, "minecraft:armorer/2/emerald_chainmail_boots"), 2);
            assertCost(helper, offer(helper, context, "minecraft:farmer/1/wheat_emerald"), 40);
            assertCost(helper, offer(helper, context, "minecraft:farmer/3/melon_emerald"), 8);
            assertCost(helper, offer(helper, context, "minecraft:butcher/1/chicken_emerald"), 14);
            assertCost(helper, offer(helper, context, "minecraft:librarian/1/emerald_bookshelf"), 9);
        });
        helper.succeed();
    }

    @GameTest
    public void enchantedCostsAreMultipliedAndCapped(GameTestHelper helper) {
        LootContext context = context(helper);
        for (int i = 0; i < 20; i++) {
            MerchantOffer sword = offer(helper, context, "minecraft:weaponsmith/1/emerald_enchanted_iron_sword");
            int base = sword.getItemCostA().count();
            helper.assertTrue(base >= 7 && base <= 21, "Unexpected base enchanted sword cost " + base);
        }
        withMultipliers(3.0, 2.0, 2.0, () -> {
            for (int i = 0; i < 20; i++) {
                int cost = offer(helper, context, "minecraft:weaponsmith/1/emerald_enchanted_iron_sword").getItemCostA().count();
                helper.assertTrue(cost >= 21 && cost <= 63, "Enchanted sword cost not tripled: " + cost);
                int chestplate = offer(helper, context, "minecraft:armorer/5/emerald_enchanted_diamond_chestplate").getItemCostA().count();
                helper.assertTrue(chestplate >= 63 && chestplate <= 64, "Enchanted chestplate cost not tripled and capped: " + chestplate);
                MerchantOffer book = offer(helper, context, "minecraft:librarian/1/emerald_and_book_enchanted_book");
                helper.assertTrue(book.getItemCostA().count() >= 3, "Enchanted book cost not multiplied: " + book.getItemCostA().count());
            }
        });
        helper.succeed();
    }

    @GameTest
    public void rebalancedTradePoolsAreApplied(GameTestHelper helper) {
        if (!AffogatoCore.CONFIG.packs.villagerTradeRebalance.get()) {
            helper.succeed();
            return;
        }
        assertTag(helper, "fletcher/level_1", "minecraft:fletcher/1/stick_emerald", false);
        assertTag(helper, "fletcher/level_1", "affogatocore:fletcher/1/oak_log_emerald", true);
        for (String wood : WOODS) assertTag(helper, "fletcher/level_1", "affogatocore:fletcher/1/" + wood + "_log_emerald", true);
        assertTag(helper, "fletcher/level_1", "minecraft:fletcher/1/emerald_arrow", true);
        assertTag(helper, "cleric/level_5", "minecraft:cleric/5/emerald_experience_bottle", false);
        assertTag(helper, "cleric/level_5", "minecraft:cleric/5/nether_wart_emerald", true);
        assertTag(helper, "farmer/level_5", "minecraft:farmer/5/emerald_golden_carrot", false);
        assertTag(helper, "farmer/level_5", "minecraft:farmer/5/emerald_glistening_melon_slice", true);
        assertTag(helper, "butcher/level_4", "minecraft:butcher/4/dried_kelp_block_emerald", false);
        if (CompatFlags.FD_LOADED) assertTag(helper, "butcher/level_4", "affogatocore:butcher/4/emerald_ham", true);
        helper.succeed();
    }

    @GameTest
    public void logTradeMatchesBiome(GameTestHelper helper) {
        if (!AffogatoCore.CONFIG.packs.villagerTradeRebalance.get()) {
            helper.succeed();
            return;
        }
        LootContext context = context(helper);
        BlockPos pos = helper.absolutePos(new BlockPos(2, 2, 2));
        Holder<Biome> biome = helper.getLevel().getBiome(pos);
        String expected = "oak";
        for (String wood : WOODS) {
            TagKey<Biome> tag = TagKey.create(Registries.BIOME, AffogatoCore.id("fletcher_logs/" + wood));
            if (biome.is(tag)) expected = wood;
        }
        int found = 0;
        for (String wood : WOODS) found += checkLogTrade(helper, context, wood, expected);
        found += checkLogTrade(helper, context, "oak", expected);
        helper.assertTrue(found == 1, "Expected exactly one log trade, got " + found + " in " + biome.getRegisteredName());
        helper.succeed();
    }

    private static int checkLogTrade(GameTestHelper helper, LootContext context, String wood, String expected) {
        MerchantOffer offer = trade(helper, "affogatocore:fletcher/1/" + wood + "_log_emerald").getOffer(context);
        if (offer == null) {
            helper.assertTrue(!wood.equals(expected), "Missing " + wood + " log trade in its biome");
            return 0;
        }
        helper.assertTrue(wood.equals(expected), "Unexpected " + wood + " log trade, expected " + expected);
        helper.assertTrue(offer.getItemCostA().itemStack().getItem().builtInRegistryHolder().getRegisteredName().equals("minecraft:" + wood + "_log"), "Wrong log item");
        helper.assertTrue(offer.getItemCostA().count() == 16, "Expected 16 logs, got " + offer.getItemCostA().count());
        helper.assertTrue(offer.getResult().is(Items.EMERALD) && offer.getResult().getCount() == 1, "Expected one emerald");
        return 1;
    }

    private static void assertTag(GameTestHelper helper, String tag, String trade, boolean present) {
        Registry<VillagerTrade> registry = helper.getLevel().registryAccess().lookupOrThrow(Registries.VILLAGER_TRADE);
        TagKey<VillagerTrade> key = TagKey.create(Registries.VILLAGER_TRADE, Identifier.withDefaultNamespace(tag));
        Optional<HolderSet.Named<VillagerTrade>> set = registry.get(key);
        helper.assertTrue(set.isPresent(), "Missing trade tag " + tag);
        boolean contains = set.get().stream().anyMatch(h -> h.is(ResourceKey.create(Registries.VILLAGER_TRADE, Identifier.parse(trade))));
        helper.assertTrue(contains == present, trade + (present ? " missing from " : " still in ") + tag);
    }

    private static VillagerTrade trade(GameTestHelper helper, String id) {
        return helper.getLevel().registryAccess().lookupOrThrow(Registries.VILLAGER_TRADE)
                .getOrThrow(ResourceKey.create(Registries.VILLAGER_TRADE, Identifier.parse(id))).value();
    }

    private static MerchantOffer offer(GameTestHelper helper, LootContext context, String id) {
        MerchantOffer offer = trade(helper, id).getOffer(context);
        helper.assertTrue(offer != null, "No offer for " + id);
        return offer;
    }

    private static void assertCost(GameTestHelper helper, MerchantOffer offer, int expected) {
        int count = offer.getItemCostA().count();
        helper.assertTrue(count == expected, "Expected cost " + expected + " for " + offer.getResult() + ", got " + count);
    }

    private static LootContext context(GameTestHelper helper) {
        Villager villager = helper.spawn(EntityTypes.VILLAGER, new BlockPos(2, 2, 2));
        villager.setNoAi(true);
        LootParams params = new LootParams.Builder(helper.getLevel())
                .withParameter(LootContextParams.ORIGIN, villager.position())
                .withParameter(LootContextParams.THIS_ENTITY, villager)
                .withParameter(LootContextParams.ADDITIONAL_COST_COMPONENT_ALLOWED, Unit.INSTANCE)
                .create(LootContextParamSets.VILLAGER_TRADE);
        return new LootContext.Builder(params).create(Optional.empty());
    }

    private static void withMultipliers(double enchanted, double gear, double produce, Runnable test) {
        ValidatedDouble enchantedOption = AffogatoCore.CONFIG.misc.enchantedTradeCostMultiplier;
        ValidatedDouble gearOption = AffogatoCore.CONFIG.misc.gearTradeCostMultiplier;
        ValidatedDouble produceOption = AffogatoCore.CONFIG.misc.produceTradeCostMultiplier;
        double previousEnchanted = enchantedOption.get();
        double previousGear = gearOption.get();
        double previousProduce = produceOption.get();
        enchantedOption.validateAndSet(enchanted);
        gearOption.validateAndSet(gear);
        produceOption.validateAndSet(produce);
        try {
            test.run();
        } finally {
            enchantedOption.validateAndSet(previousEnchanted);
            gearOption.validateAndSet(previousGear);
            produceOption.validateAndSet(previousProduce);
        }
    }
}
