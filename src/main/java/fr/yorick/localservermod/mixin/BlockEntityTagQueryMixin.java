package fr.yorick.localservermod.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fr.yorick.localservermod.SimpleServerMod;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerGamePacketListenerImpl.class)
abstract class BlockEntityTagQueryMixin {
    @Shadow
    public ServerPlayer player;

    @WrapOperation(method = "handleBlockEntityTagQuery", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/server/level/ServerLevel;getBlockEntity(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/entity/BlockEntity;"))
    private BlockEntity chestLock$filterTagQuery(ServerLevel world, BlockPos pos, Operation<BlockEntity> original) {
        BlockEntity blockEntity = original.call(world, pos);
        return blockEntity == null || SimpleServerMod.canPreviewContainer(player, world, pos) ? blockEntity : null;
    }
}
