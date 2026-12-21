package me.pajic.affogatocore.villager;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import me.pajic.affogatocore.AffogatoCore;
import me.pajic.affogatocore.item.ModItems;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.EntityTracker;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.gossip.GossipType;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public class VillagerWeddings {

    private static final double PARTNER_RANGE = 8.0;
    private static final int BREED_TARGET_RANGE_SQR = 8 * 8;

    public record Engagement(UUID giver, UUID partner) {
        public static final Codec<Engagement> CODEC = RecordCodecBuilder.create(i -> i.group(
                UUIDUtil.CODEC.fieldOf("giver").forGetter(Engagement::giver),
                UUIDUtil.CODEC.fieldOf("partner").forGetter(Engagement::partner)
        ).apply(i, Engagement::new));
    }

    public static final AttachmentType<Engagement> ENGAGEMENT = AttachmentRegistry.create(
            AffogatoCore.id("engagement"), builder -> builder.persistent(Engagement.CODEC)
    );
    public static final AttachmentType<List<UUID>> FORMER_PARTNERS = AttachmentRegistry.create(
            AffogatoCore.id("former_partners"), builder -> builder.persistent(UUIDUtil.CODEC.listOf())
    );

    public static void init() {
        UseEntityCallback.EVENT.register(VillagerWeddings::onUseEntity);
    }

    public static boolean enabled() {
        return AffogatoCore.CONFIG.misc.villagerWeddingRings.get();
    }

    public static boolean canBreed(Villager villager) {
        if (!enabled()) return true;
        Engagement engagement = villager.getAttached(ENGAGEMENT);
        return engagement != null && trusts(villager, engagement.giver());
    }

    public static boolean canPair(Villager villager, Villager other) {
        if (villager == other || !villager.canBreed() || !other.canBreed()) return false;
        if (!enabled()) return true;
        Engagement engagement = villager.getAttached(ENGAGEMENT);
        Engagement otherEngagement = other.getAttached(ENGAGEMENT);
        return engagement != null && otherEngagement != null &&
                engagement.partner().equals(other.getUUID()) &&
                otherEngagement.partner().equals(villager.getUUID()) &&
                !wereCouple(villager, other);
    }

    public static boolean canPairWithBreedTarget(Villager villager) {
        return villager.getBrain().getMemory(MemoryModuleType.BREED_TARGET)
                .filter(target -> target instanceof Villager)
                .map(target -> canPair(villager, (Villager) target))
                .orElse(false);
    }

    public static BehaviorControl<Villager> findBreedTarget(float speedModifier) {
        return BehaviorBuilder.create(i -> i.group(
                i.registered(MemoryModuleType.BREED_TARGET),
                i.registered(MemoryModuleType.LOOK_TARGET),
                i.absent(MemoryModuleType.WALK_TARGET),
                i.present(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
        ).apply(i, (breedTarget, lookTarget, walkTarget, nearestEntities) -> (_, body, _) -> {
            if (!body.canBreed()) return false;
            NearestVisibleLivingEntities entities = i.get(nearestEntities);
            Optional<LivingEntity> closest = entities.findClosest(mob ->
                    mob.is(EntityTypes.VILLAGER) && mob.distanceToSqr(body) <= BREED_TARGET_RANGE_SQR && canPair(body, (Villager) mob)
            );
            if (closest.isEmpty()) return false;
            LivingEntity mob = closest.get();
            breedTarget.set((AgeableMob) mob);
            lookTarget.set(new EntityTracker(mob, true));
            walkTarget.set(new WalkTarget(new EntityTracker(mob, false), speedModifier, 2));
            return true;
        }));
    }

    public static void onChildBorn(ServerLevel level, Villager source, Villager target) {
        spawnSiblings(level, source, target);
        if (!enabled()) return;
        Set<UUID> givers = new LinkedHashSet<>();
        Engagement sourceEngagement = source.removeAttached(ENGAGEMENT);
        Engagement targetEngagement = target.removeAttached(ENGAGEMENT);
        if (sourceEngagement != null) givers.add(sourceEngagement.giver());
        if (targetEngagement != null) givers.add(targetEngagement.giver());
        addFormerPartner(source, target);
        addFormerPartner(target, source);
        int reward = AffogatoCore.CONFIG.misc.weddingRingReputationReward.get();
        if (reward <= 0) return;
        for (UUID giver : givers) {
            source.getGossips().add(giver, GossipType.MINOR_POSITIVE, reward);
            target.getGossips().add(giver, GossipType.MINOR_POSITIVE, reward);
        }
    }

    public static boolean wereCouple(Villager villager, Villager other) {
        return formerPartners(villager).contains(other.getUUID()) || formerPartners(other).contains(villager.getUUID());
    }

    public static boolean isEngaged(ServerLevel level, Villager villager) {
        Engagement engagement = villager.getAttached(ENGAGEMENT);
        if (engagement == null) return false;
        if (level.getEntity(engagement.partner()) instanceof Villager partner && partner.isAlive()) {
            Engagement partnerEngagement = partner.getAttached(ENGAGEMENT);
            return partnerEngagement != null && partnerEngagement.partner().equals(villager.getUUID());
        }
        return false;
    }

    private static void spawnSiblings(ServerLevel level, Villager source, Villager target) {
        double tripletChance = AffogatoCore.CONFIG.misc.villagerTripletChance.get();
        double twinChance = AffogatoCore.CONFIG.misc.villagerTwinChance.get();
        double roll = source.getRandom().nextDouble();
        int siblings = roll < tripletChance ? 2 : roll < tripletChance + twinChance ? 1 : 0;
        for (int n = 0; n < siblings; n++) {
            Villager sibling = source.getBreedOffspring(level, target);
            if (sibling == null) return;
            sibling.setAge(-24000);
            sibling.snapTo(source.getX(), source.getY(), source.getZ(), 0.0F, 0.0F);
            level.addFreshEntityWithPassengers(sibling);
            level.broadcastEntityEvent(sibling, (byte) 12);
        }
    }

    private static List<UUID> formerPartners(Villager villager) {
        List<UUID> partners = villager.getAttached(FORMER_PARTNERS);
        return partners == null ? List.of() : partners;
    }

    private static void addFormerPartner(Villager villager, Villager partner) {
        List<UUID> partners = new ArrayList<>(formerPartners(villager));
        if (partners.contains(partner.getUUID())) return;
        partners.add(partner.getUUID());
        villager.setAttached(FORMER_PARTNERS, List.copyOf(partners));
    }

    private static InteractionResult onUseEntity(Player player, Level level, InteractionHand hand, Entity entity, @Nullable EntityHitResult hitResult) {
        if (!enabled() || player.isSpectator() || !(entity instanceof Villager villager) || villager.isBaby()) return InteractionResult.PASS;
        ItemStack stack = player.getItemInHand(hand);
        if (!stack.is(ModItems.WEDDING_RING)) return InteractionResult.PASS;
        if (!(level instanceof ServerLevel serverLevel)) return InteractionResult.SUCCESS;
        if (isEngaged(serverLevel, villager)) return refuse(player, "already_engaged");
        if (!trusts(villager, player.getUUID())) return refuse(serverLevel, player, villager, "distrust");
        Villager partner = findPartner(serverLevel, villager, player);
        if (partner == null) return refuse(player, "no_partner");
        villager.setAttached(ENGAGEMENT, new Engagement(player.getUUID(), partner.getUUID()));
        partner.setAttached(ENGAGEMENT, new Engagement(player.getUUID(), villager.getUUID()));
        stack.consume(1, player);
        celebrate(serverLevel, villager);
        celebrate(serverLevel, partner);
        player.sendOverlayMessage(Component.translatable("affogatocore.wedding_ring.engaged"));
        return InteractionResult.SUCCESS;
    }

    private static @Nullable Villager findPartner(ServerLevel level, Villager villager, Player player) {
        return level.getEntitiesOfClass(
                        Villager.class,
                        villager.getBoundingBox().inflate(PARTNER_RANGE),
                        other -> other != villager && other.isAlive() && !other.isBaby() &&
                                !isEngaged(level, other) && !wereCouple(villager, other) &&
                                trusts(other, player.getUUID())
                ).stream()
                .min(Comparator.comparingDouble(villager::distanceToSqr))
                .orElse(null);
    }

    private static boolean trusts(Villager villager, UUID player) {
        return villager.getGossips().getReputation(player, _ -> true) >= AffogatoCore.CONFIG.misc.weddingRingReputation.get();
    }

    private static void celebrate(ServerLevel level, Villager villager) {
        level.sendParticles(ParticleTypes.HEART, villager.getX(), villager.getY() + villager.getBbHeight() + 0.3, villager.getZ(), 5, 0.4, 0.3, 0.4, 0.0);
        level.playSound(null, villager.getX(), villager.getY(), villager.getZ(), SoundEvents.VILLAGER_CELEBRATE, SoundSource.NEUTRAL, 1.0F, 1.0F);
    }

    private static InteractionResult refuse(Player player, String reason) {
        player.sendOverlayMessage(Component.translatable("affogatocore.wedding_ring." + reason));
        return InteractionResult.FAIL;
    }

    private static InteractionResult refuse(ServerLevel level, Player player, Villager villager, String reason) {
        level.sendParticles(ParticleTypes.ANGRY_VILLAGER, villager.getX(), villager.getY() + villager.getBbHeight() + 0.3, villager.getZ(), 3, 0.3, 0.2, 0.3, 0.0);
        level.playSound(null, villager.getX(), villager.getY(), villager.getZ(), SoundEvents.VILLAGER_NO, SoundSource.NEUTRAL, 1.0F, 1.0F);
        return refuse(player, reason);
    }
}
