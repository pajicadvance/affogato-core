package me.pajic.affogatocore.gametest;

import me.pajic.affogatocore.AffogatoCore;
import me.pajic.affogatocore.util.LootEntryReplacement;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class EquipmentLootGameTests {

    @GameTest
    public void mobEquipmentIsNotReplaced(GameTestHelper helper) {
        Zombie zombie = helper.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(1, 1, 1));
        LootParams params = new LootParams.Builder(helper.getLevel())
                .withParameter(LootContextParams.THIS_ENTITY, zombie)
                .withParameter(LootContextParams.ORIGIN, zombie.position())
                .create(LootContextParamSets.EQUIPMENT);
        withSwordReplacement(() -> {
            LootTable table = table(helper, "equipment/trial_chamber_melee");
            boolean sword = false;
            for (int i = 0; i < 200; i++) {
                sword |= table.getRandomItems(params).stream().anyMatch(stack -> stack.is(Items.IRON_SWORD));
            }
            helper.assertTrue(sword, "Iron swords were replaced in mob equipment");
        });
        helper.succeed();
    }

    @GameTest
    public void chestLootIsReplaced(GameTestHelper helper) {
        LootParams params = new LootParams.Builder(helper.getLevel())
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(new BlockPos(1, 1, 1))))
                .create(LootContextParamSets.CHEST);
        withSwordReplacement(() -> {
            LootTable table = table(helper, "chests/village/village_weaponsmith");
            for (int i = 0; i < 200; i++) {
                helper.assertFalse(table.getRandomItems(params).stream().anyMatch(stack -> stack.is(Items.IRON_SWORD)), "Iron sword was not replaced in chest loot");
            }
        });
        helper.succeed();
    }

    private static LootTable table(GameTestHelper helper, String path) {
        return helper.getLevel().getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, Identifier.withDefaultNamespace(path)));
    }

    private static void withSwordReplacement(Runnable test) {
        List<LootEntryReplacement> original = List.copyOf(AffogatoCore.CONFIG.loot.lootEntryReplacements.get());
        AffogatoCore.CONFIG.loot.lootEntryReplacements.validateAndSet(List.of(new LootEntryReplacement("minecraft:iron_sword", "minecraft:iron_ingot", 2)));
        try {
            test.run();
        } finally {
            AffogatoCore.CONFIG.loot.lootEntryReplacements.validateAndSet(original);
        }
    }
}
