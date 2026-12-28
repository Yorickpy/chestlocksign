package fr.yorick.localservermod.mixin;

import fr.yorick.localservermod.SimpleServerMod;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DispenserBlock.class)
abstract class DropperMixin {
    // Forge can transfer directly through its item handler before vanilla checks the target.
    @Inject(method = "dispenseFrom", at = @At("HEAD"), cancellable = true)
    private void chestLock$denyTransfer(ServerLevel level, BlockState state, BlockPos pos, CallbackInfo ci) {
        if (SimpleServerMod.isAutomationProtectedInventory(level, pos.relative(state.getValue(DispenserBlock.FACING)))) {
            ci.cancel();
        }
    }
}
