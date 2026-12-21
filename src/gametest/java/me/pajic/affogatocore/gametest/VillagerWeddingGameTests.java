package me.pajic.affogatocore.gametest;

import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedBoolean;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedDouble;
import me.pajic.affogatocore.AffogatoCore;
import me.pajic.affogatocore.item.ModItems;
import me.pajic.affogatocore.villager.VillagerWeddings;
import me.pajic.affogatocore.villager.VillagerWeddings.Engagement;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.gossip.GossipType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;

import java.util.UUID;

public class VillagerWeddingGameTests {

    @GameTest
    public void ringRefusedWithoutTrust(GameTestHelper helper) {
        withWeddings(helper, 0.0, 0.0, () -> {
            ServerPlayer player = survivalPlayer(helper);
            try {
                Villager villager = spawnAdult(helper, 2, 2);
                spawnAdult(helper, 4, 2);
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.WEDDING_RING, 2));
                InteractionResult result = useOn(helper, player, villager);
                helper.assertTrue(result == InteractionResult.FAIL, "Expected FAIL without trust, got " + result);
                helper.assertTrue(player.getMainHandItem().getCount() == 2, "Ring was consumed on refusal");
                helper.assertTrue(!villager.hasAttached(VillagerWeddings.ENGAGEMENT), "Villager got engaged without trust");
            } finally {
                player.connection.disconnect(Component.empty());
            }
        });
    }

    @GameTest
    public void ringEngagesNearestTrustingPartner(GameTestHelper helper) {
        withWeddings(helper, 0.0, 0.0, () -> {
            ServerPlayer player = survivalPlayer(helper);
            try {
                UUID id = player.getUUID();
                Villager villager = trusting(spawnAdult(helper, 2, 2), id);
                Villager near = trusting(spawnAdult(helper, 4, 2), id);
                Villager far = trusting(spawnAdult(helper, 7, 2), id);
                Villager closestDistrustful = spawnAdult(helper, 3, 2);
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.WEDDING_RING, 2));
                InteractionResult result = useOn(helper, player, villager);
                helper.assertTrue(result instanceof InteractionResult.Success, "Expected SUCCESS, got " + result);
                helper.assertTrue(player.getMainHandItem().getCount() == 1, "Expected one ring consumed");
                helper.assertTrue(new Engagement(id, near.getUUID()).equals(villager.getAttached(VillagerWeddings.ENGAGEMENT)), "Target not engaged to nearest partner");
                helper.assertTrue(new Engagement(id, villager.getUUID()).equals(near.getAttached(VillagerWeddings.ENGAGEMENT)), "Nearest partner not engaged to target");
                helper.assertTrue(!far.hasAttached(VillagerWeddings.ENGAGEMENT), "Farther villager got engaged");
                helper.assertTrue(!closestDistrustful.hasAttached(VillagerWeddings.ENGAGEMENT), "Distrustful villager got engaged");
                InteractionResult again = useOn(helper, player, villager);
                helper.assertTrue(again == InteractionResult.FAIL, "Expected FAIL on engaged villager, got " + again);
                helper.assertTrue(player.getMainHandItem().getCount() == 1, "Ring consumed on engaged villager");
            } finally {
                player.connection.disconnect(Component.empty());
            }
        });
    }

    @GameTest
    public void ringRefusedWithoutPartner(GameTestHelper helper) {
        withWeddings(helper, 0.0, 0.0, () -> {
            ServerPlayer player = survivalPlayer(helper);
            try {
                Villager villager = trusting(spawnAdult(helper, 2, 2), player.getUUID());
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.WEDDING_RING, 1));
                InteractionResult result = useOn(helper, player, villager);
                helper.assertTrue(result == InteractionResult.FAIL, "Expected FAIL without partner, got " + result);
                helper.assertTrue(player.getMainHandItem().getCount() == 1, "Ring consumed without partner");
                helper.assertTrue(!villager.hasAttached(VillagerWeddings.ENGAGEMENT), "Villager engaged without partner");
            } finally {
                player.connection.disconnect(Component.empty());
            }
        });
    }

    @GameTest
    public void breedingNeedsEngagementAndLastingTrust(GameTestHelper helper) {
        withWeddings(helper, 0.0, 0.0, () -> {
            UUID id = UUID.randomUUID();
            Villager villager = fed(trusting(spawnAdult(helper, 2, 2), id));
            helper.assertTrue(!villager.canBreed(), "Fed villager bred without a ring");
            villager.setAttached(VillagerWeddings.ENGAGEMENT, new Engagement(id, UUID.randomUUID()));
            helper.assertTrue(villager.canBreed(), "Engaged, fed and trusting villager can't breed");
            villager.getGossips().add(id, GossipType.MINOR_NEGATIVE, 10);
            helper.assertTrue(!villager.canBreed(), "Villager still breeds after losing trust");
            Villager hungry = trusting(spawnAdult(helper, 4, 2), id);
            hungry.setAttached(VillagerWeddings.ENGAGEMENT, new Engagement(id, UUID.randomUUID()));
            helper.assertTrue(!hungry.canBreed(), "Engaged villager bred without food");
        });
    }

    @GameTest
    public void engagedVillagersOnlyPairWithEachOther(GameTestHelper helper) {
        withWeddings(helper, 0.0, 0.0, () -> {
            UUID id = UUID.randomUUID();
            Villager a = fed(trusting(spawnAdult(helper, 2, 2), id));
            Villager b = fed(trusting(spawnAdult(helper, 3, 2), id));
            Villager c = fed(trusting(spawnAdult(helper, 4, 2), id));
            Villager d = fed(trusting(spawnAdult(helper, 5, 2), id));
            engage(id, a, b);
            engage(id, c, d);
            helper.assertTrue(VillagerWeddings.canPair(a, b) && VillagerWeddings.canPair(c, d), "Engaged couples can't pair");
            helper.assertTrue(!VillagerWeddings.canPair(a, c) && !VillagerWeddings.canPair(b, d), "Villagers paired outside their engagement");
        });
    }

    @GameTest
    public void birthEndsEngagementAndRewardsGiver(GameTestHelper helper) {
        withWeddings(helper, 0.0, 0.0, () -> {
            UUID id = UUID.randomUUID();
            Villager source = trusting(spawnAdult(helper, 2, 2), id);
            Villager target = trusting(spawnAdult(helper, 4, 2), id);
            engage(id, source, target);
            VillagerWeddings.onChildBorn(helper.getLevel(), source, target);
            helper.assertTrue(!source.hasAttached(VillagerWeddings.ENGAGEMENT) && !target.hasAttached(VillagerWeddings.ENGAGEMENT), "Engagement not cleared after birth");
            helper.assertTrue(VillagerWeddings.wereCouple(source, target), "Couple not recorded after birth");
            int reward = AffogatoCore.CONFIG.misc.weddingRingReputationReward.get();
            int expected = Math.min(20 + reward, GossipType.MINOR_POSITIVE.max);
            helper.assertTrue(reputation(source, id) == expected, "Source reputation " + reputation(source, id) + ", expected " + expected);
            helper.assertTrue(reputation(target, id) == expected, "Target reputation " + reputation(target, id) + ", expected " + expected);
        });
    }

    @GameTest
    public void formerCoupleCannotMarryAgain(GameTestHelper helper) {
        withWeddings(helper, 0.0, 0.0, () -> {
            ServerPlayer player = survivalPlayer(helper);
            try {
                UUID id = player.getUUID();
                Villager source = fed(trusting(spawnAdult(helper, 2, 2), id));
                Villager target = fed(trusting(spawnAdult(helper, 3, 2), id));
                engage(id, source, target);
                VillagerWeddings.onChildBorn(helper.getLevel(), source, target);
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.WEDDING_RING, 2));
                InteractionResult result = useOn(helper, player, source);
                helper.assertTrue(result == InteractionResult.FAIL, "Expected FAIL when only a former partner is nearby, got " + result);
                helper.assertTrue(player.getMainHandItem().getCount() == 2, "Ring consumed for a former couple");
                engage(id, source, target);
                helper.assertTrue(!VillagerWeddings.canPair(source, target), "Former couple can pair again");
                source.removeAttached(VillagerWeddings.ENGAGEMENT);
                target.removeAttached(VillagerWeddings.ENGAGEMENT);
                Villager newcomer = trusting(spawnAdult(helper, 6, 2), id);
                InteractionResult second = useOn(helper, player, source);
                helper.assertTrue(second instanceof InteractionResult.Success, "Expected SUCCESS with a new partner, got " + second);
                helper.assertTrue(new Engagement(id, newcomer.getUUID()).equals(source.getAttached(VillagerWeddings.ENGAGEMENT)), "Former partner chosen over a new one");
            } finally {
                player.connection.disconnect(Component.empty());
            }
        });
    }

    @GameTest
    public void twinChanceAddsOneSibling(GameTestHelper helper) {
        withWeddings(helper, 1.0, 0.0, () -> {
            Villager source = spawnAdult(helper, 2, 2);
            Villager target = spawnAdult(helper, 4, 2);
            VillagerWeddings.onChildBorn(helper.getLevel(), source, target);
            helper.assertTrue(babies(helper, source) == 1, "Expected 1 extra child for twins, got " + babies(helper, source));
        });
    }

    @GameTest
    public void tripletChanceAddsTwoSiblings(GameTestHelper helper) {
        withWeddings(helper, 0.0, 1.0, () -> {
            Villager source = spawnAdult(helper, 2, 2);
            Villager target = spawnAdult(helper, 4, 2);
            VillagerWeddings.onChildBorn(helper.getLevel(), source, target);
            helper.assertTrue(babies(helper, source) == 2, "Expected 2 extra children for triplets, got " + babies(helper, source));
        });
    }

    private static void withWeddings(GameTestHelper helper, double twinChance, double tripletChance, Runnable test) {
        ValidatedBoolean option = AffogatoCore.CONFIG.misc.villagerWeddingRings;
        ValidatedDouble twins = AffogatoCore.CONFIG.misc.villagerTwinChance;
        ValidatedDouble triplets = AffogatoCore.CONFIG.misc.villagerTripletChance;
        boolean previous = option.get();
        double previousTwins = twins.get();
        double previousTriplets = triplets.get();
        option.validateAndSet(true);
        twins.validateAndSet(twinChance);
        triplets.validateAndSet(tripletChance);
        try {
            test.run();
        } finally {
            option.validateAndSet(previous);
            twins.validateAndSet(previousTwins);
            triplets.validateAndSet(previousTriplets);
        }
        helper.succeed();
    }

    private static ServerPlayer survivalPlayer(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        return player;
    }

    private static Villager spawnAdult(GameTestHelper helper, int x, int z) {
        Villager villager = helper.spawn(EntityTypes.VILLAGER, new BlockPos(x, 1, z));
        villager.setNoAi(true);
        villager.setAge(0);
        return villager;
    }

    private static Villager trusting(Villager villager, UUID player) {
        villager.getGossips().add(player, GossipType.MINOR_POSITIVE, 20);
        return villager;
    }

    private static Villager fed(Villager villager) {
        villager.getInventory().addItem(new ItemStack(Items.BREAD, 3));
        return villager;
    }

    private static void engage(UUID giver, Villager villager, Villager partner) {
        villager.setAttached(VillagerWeddings.ENGAGEMENT, new Engagement(giver, partner.getUUID()));
        partner.setAttached(VillagerWeddings.ENGAGEMENT, new Engagement(giver, villager.getUUID()));
    }

    private static int reputation(Villager villager, UUID player) {
        return villager.getGossips().getReputation(player, _ -> true);
    }

    private static int babies(GameTestHelper helper, Villager parent) {
        return helper.getLevel().getEntitiesOfClass(Villager.class, parent.getBoundingBox().inflate(6), Villager::isBaby).size();
    }

    private static InteractionResult useOn(GameTestHelper helper, ServerPlayer player, Villager villager) {
        return UseEntityCallback.EVENT.invoker().interact(player, helper.getLevel(), InteractionHand.MAIN_HAND, villager, null);
    }
}
