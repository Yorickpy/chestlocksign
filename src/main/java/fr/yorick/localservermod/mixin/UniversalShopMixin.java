package fr.yorick.localservermod.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fr.yorick.localservermod.ShopLink;
import fr.yorick.localservermod.SimpleServerMod;
import net.minecraft.core.BlockPos;
import net.minecraft.server.players.NameAndId;
import net.minecraft.world.Container;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import java.util.UUID;

@Pseudo
@Mixin(targets = "eu.pb4.universalshops.registry.TradeShopBlockEntity", remap = false)
abstract class UniversalShopMixin implements ShopLink {
    @Shadow public BlockPos containerPos;
    @Shadow public NameAndId owner;

    @Override public BlockPos chestLock$stockPos() { return containerPos; }
    @Override public UUID chestLock$ownerId() { return owner == null ? null : owner.id(); }

    @WrapOperation(method = "getContainer", at = @At(value = "INVOKE",
        target = "Leu/pb4/universalshops/other/USUtil;getInventoryAt(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/Container;"))
    private Container chestLock$readStock(Level world, BlockPos pos, Operation<Container> original) {
        return SimpleServerMod.shopStock(world, pos, owner, () -> original.call(world, pos));
    }
}
