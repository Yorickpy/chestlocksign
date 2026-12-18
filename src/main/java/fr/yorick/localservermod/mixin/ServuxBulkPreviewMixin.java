package fr.yorick.localservermod.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import fr.yorick.localservermod.SimpleServerMod;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "fi.dy.masa.servux.dataproviders.LitematicsDataProvider", remap = false)
abstract class ServuxBulkPreviewMixin {
    @WrapOperation(method = "onBulkEntityRequest", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/server/level/ServerLevel;getBlockEntity(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/entity/BlockEntity;"))
    private BlockEntity chestLock$filterBulkPreview(ServerLevel world, BlockPos pos, Operation<BlockEntity> original,
                                                     @Local(argsOnly = true) ServerPlayer player) {
        BlockEntity blockEntity = original.call(world, pos);
        return blockEntity == null || SimpleServerMod.canPreviewContainer(player, world, pos) ? blockEntity : null;
    }
}
