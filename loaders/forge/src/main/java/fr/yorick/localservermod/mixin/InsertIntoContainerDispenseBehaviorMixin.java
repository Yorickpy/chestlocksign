package fr.yorick.localservermod.mixin;

import fr.yorick.localservermod.SimpleServerMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior.DispenseResult;
import net.minecraft.core.dispenser.InsertIntoContainerDispenseBehavior;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(InsertIntoContainerDispenseBehavior.class)
public abstract class InsertIntoContainerDispenseBehaviorMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private void localServerMod$blockInsertionIntoPrivateContainer(
        BlockSource source,
        ItemStack stack,
        CallbackInfoReturnable<DispenseResult> cir
    ) {
        BlockPos target = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
        if (SimpleServerMod.isAutomationProtectedInventory(source.level(), target)) {
            cir.setReturnValue(DispenseResult.stoppingFailure());
        }
    }
}
