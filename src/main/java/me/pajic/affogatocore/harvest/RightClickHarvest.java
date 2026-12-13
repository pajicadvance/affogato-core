package me.pajic.affogatocore.harvest;

import me.pajic.affogatocore.AffogatoCore;
import me.pajic.affogatocore.CompatFlags;
import me.pajic.affogatocore.integration.FDHarvestCompat;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class RightClickHarvest {

    public static void init() {
        UseBlockCallback.EVENT.register(RightClickHarvest::onUseBlock);
    }

    private static InteractionResult onUseBlock(Player player, Level level, InteractionHand hand, BlockHitResult hitResult) {
        if (!AffogatoCore.CONFIG.misc.rightClickHarvest.get() ||
                hand != InteractionHand.MAIN_HAND || player.isSpectator() ||
                player.isSecondaryUseActive() || !player.mayBuild()) return InteractionResult.PASS;
        BlockPos pos = hitResult.getBlockPos();
        BlockState state = level.getBlockState(pos);
        if (CompatFlags.FD_LOADED) {
            pos = FDHarvestCompat.harvestPos(level, pos, state);
            state = level.getBlockState(pos);
        }
        Harvest harvest = getHarvest(state);
        if (harvest == null || !level.mayInteract(player, pos)) return InteractionResult.PASS;
        if (level instanceof ServerLevel serverLevel) harvest(serverLevel, pos, state, harvest, player);
        return InteractionResult.SUCCESS;
    }

    private static @Nullable Harvest getHarvest(BlockState state) {
        Block block = state.getBlock();
        if (CompatFlags.FD_LOADED && FDHarvestCompat.isHarvestedNatively(block)) return null;
        return switch (block) {
            case CropBlock crop -> {
                if (!crop.isMaxAge(state)) yield null;
                boolean keepsSeed = CompatFlags.FD_LOADED && FDHarvestCompat.keepsSeed(block);
                yield new Harvest(crop.getStateForAge(0), !keepsSeed);
            }
            case NetherWartBlock _ when state.getValue(NetherWartBlock.AGE) == NetherWartBlock.MAX_AGE ->
                    new Harvest(state.setValue(NetherWartBlock.AGE, 0), true);
            case CocoaBlock _ when state.getValue(CocoaBlock.AGE) == CocoaBlock.MAX_AGE ->
                    new Harvest(state.setValue(CocoaBlock.AGE, 0), true);
            default -> null;
        };
    }

    private static void harvest(ServerLevel level, BlockPos pos, BlockState state, Harvest harvest, Player player) {
        List<ItemStack> drops = Block.getDrops(state, level, pos, null, player, player.getMainHandItem());
        if (harvest.consumesSeed()) {
            ItemStack seed = state.getCloneItemStack(level, pos, false);
            for (ItemStack drop : drops) {
                if (ItemStack.isSameItem(drop, seed)) {
                    drop.shrink(1);
                    break;
                }
            }
        }
        drops.forEach(drop -> Block.popResource(level, pos, drop));
        level.setBlock(pos, harvest.replantState(), Block.UPDATE_ALL);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, harvest.replantState()));
        BlockSoundSet sounds = state.getSounds(level);
        sounds.breakSound().ifPresent(sound -> level.playSound(
                null, pos, sound.value(), SoundSource.BLOCKS,
                (sounds.volume() + 1.0F) / 2.0F, sounds.pitch() * 0.8F
        ));
    }

    private record Harvest(BlockState replantState, boolean consumesSeed) {}
}
