package net.mrlolf.telekinesis.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.mrlolf.telekinesis.event.BlockItemDropEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

import static net.minecraft.world.level.block.Block.getDrops;

@Mixin(Block.class)
public abstract class BlockItemDropMixin {
    @Inject(at = @At("HEAD"), cancellable = true, method = "dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;)V")
    private static void generateBlockItemDropEvent(BlockState state, Level world, BlockPos pos, BlockEntity blockEntity, Entity entity, ItemStack stack, CallbackInfo ci) {
        if (world instanceof ServerLevel) {
            List<ItemStack> itemStackList = getDrops(state, (ServerLevel)world, pos, blockEntity, entity, stack);
            boolean shouldDrop = BlockItemDropEvent.EVENT.invoker().onBlockItemDrop(state, world, pos, blockEntity, entity, stack, itemStackList);
            if (!shouldDrop) {
                ci.cancel();
            }
        }
    }
}
