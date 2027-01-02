package io.github.ducklearnit.vaeloria.platform;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Người chơi bấm vào khối, món đồ hay thực thể. Gửi ở cả máy khách lẫn máy chủ. */
public abstract class PlayerInteractEvent extends PlayerEvent {
    private final InteractionHand hand;
    private final BlockPos pos;
    private InteractionResult cancellationResult = InteractionResult.FAIL;

    protected PlayerInteractEvent(Player entity, InteractionHand hand, BlockPos pos) {
        super(entity);
        this.hand = hand;
        this.pos = pos;
    }

    public InteractionHand getHand() {
        return hand;
    }

    public BlockPos getPos() {
        return pos;
    }

    public Level getLevel() {
        return getEntity().level();
    }

    public ItemStack getItemStack() {
        return getEntity().getItemInHand(hand);
    }

    public InteractionResult getCancellationResult() {
        return cancellationResult;
    }

    public void setCancellationResult(InteractionResult result) {
        cancellationResult = result;
    }

    public static class RightClickBlock extends PlayerInteractEvent {

        public RightClickBlock(Player entity, InteractionHand hand, BlockPos pos) {
            super(entity, hand, pos);
        }
    }

    public static class RightClickItem extends PlayerInteractEvent {

        public RightClickItem(Player entity, InteractionHand hand) {
            super(entity, hand, entity.blockPosition());
        }
    }

    public static class LeftClickBlock extends PlayerInteractEvent {

        public LeftClickBlock(Player entity, BlockPos pos) {
            super(entity, InteractionHand.MAIN_HAND, pos);
        }
    }

    public static class EntityInteract extends PlayerInteractEvent {
        private final Entity target;

        public Entity getTarget() {
            return target;
        }

        public EntityInteract(Player entity, InteractionHand hand, Entity target) {
            super(entity, hand, target.blockPosition());
            this.target = target;
        }
    }
}
