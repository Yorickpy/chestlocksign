package fr.yorick.localservermod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.Result;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickBlock;
import net.minecraftforge.event.level.BlockEvent.BreakEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.registries.RegisterEvent;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;

@Mod.EventBusSubscriber(modid = SimpleServerMod.MOD_ID)
public final class ChestLockTests {
    @SubscribeEvent
    public static void register(RegisterEvent event) {
        event.register(Registries.TEST_FUNCTION, registry -> {
            registry.register(Identifier.fromNamespaceAndPath(SimpleServerMod.MOD_ID, "persistence"), ChestLockTests::persistence);
            registry.register(Identifier.fromNamespaceAndPath(SimpleServerMod.MOD_ID, "permissions"), ChestLockTests::permissions);
            registry.register(Identifier.fromNamespaceAndPath(SimpleServerMod.MOD_ID, "doors"), ChestLockTests::doors);
            registry.register(Identifier.fromNamespaceAndPath(SimpleServerMod.MOD_ID, "containers"), ChestLockTests::containers);
            registry.register(Identifier.fromNamespaceAndPath(SimpleServerMod.MOD_ID, "double_chest"), ChestLockTests::doubleChest);
            registry.register(Identifier.fromNamespaceAndPath(SimpleServerMod.MOD_ID, "automation"), ChestLockTests::automation);
            registry.register(Identifier.fromNamespaceAndPath(SimpleServerMod.MOD_ID, "access"), ChestLockTests::lockAndBreak);
            registry.register(Identifier.fromNamespaceAndPath(SimpleServerMod.MOD_ID, "mechanics"), ChestLockTests::mechanics);
        });
    }
    private static boolean use(ServerPlayer player, BlockPos pos, Direction face) {
        var hit = new BlockHitResult(Vec3.atCenterOf(pos), face, pos, false);
        return RightClickBlock.BUS.post(new RightClickBlock(player, InteractionHand.MAIN_HAND, pos, hit));
    }

    private static boolean deniedBreak(ServerPlayer player, BlockPos pos) {
        var level = player.level();
        var event = new BreakEvent(level, pos, level.getBlockState(pos), player, Result.DEFAULT);
        BreakEvent.BUS.fire(event);
        return event.getResult().isDenied();
    }

    private static BlockPos chest(GameTestHelper h, ServerPlayer owner) {
        var pos = h.absolutePos(new BlockPos(1, 1, 1));
        var level = h.getLevel();
        level.setBlockAndUpdate(pos, Blocks.CHEST.defaultBlockState());
        h.assertTrue(!use(owner, pos, Direction.EAST), "unlocked chest must open");
        owner.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.OAK_SIGN));
        h.assertTrue(use(owner, pos, Direction.EAST), "placement was not handled");
        h.assertTrue(owner.getMainHandItem().isEmpty(), "survival placement consumes one sign");
        h.assertTrue(level.getBlockEntity(pos.east()) instanceof SignBlockEntity, "missing sign");
        return pos;
    }

    public static void lockAndBreak(GameTestHelper h) {
        var owner = h.makeMockServerPlayer(false);
        var other = h.makeMockServerPlayer(false);
        var pos = chest(h, owner);
        h.assertTrue(!use(owner, pos, Direction.UP), "owner denied");
        h.assertTrue(use(other, pos, Direction.UP), "different UUID with same name allowed");
        h.assertTrue(use(other, pos.east(), Direction.EAST), "outsider could edit owner sign");
        h.assertTrue(deniedBreak(other, pos.east()), "outsider could remove owner sign");
        h.assertTrue(deniedBreak(other, pos), "outsider could break chest");
        h.assertTrue(deniedBreak(owner, pos), "owner must remove sign first");
        h.assertTrue(!deniedBreak(owner, pos.east()), "owner could not remove sign");
        h.getLevel().removeBlock(pos.east(), false);
        h.assertTrue(!use(other, pos, Direction.UP), "lock persisted after removing sign");
        System.out.println("CHESTLOCK_SCENARIO_PASSED");
        h.succeed();
    }

    public static void mechanics(GameTestHelper h) {
        var pos = chest(h, h.makeMockServerPlayer(false));
        var level = h.getLevel();
        h.assertTrue(SimpleServerMod.isExplosionProtected(level, pos), "explosion: chest");
        h.assertTrue(SimpleServerMod.isExplosionProtected(level, pos.east()), "explosion: sign");
        h.assertTrue(!PistonBaseBlock.isPushable(level.getBlockState(pos.east()), level, pos.east(),
            Direction.UP, true, Direction.UP), "piston could destroy sign");
        h.assertTrue(HopperBlockEntity.getContainerAt(level, pos) == null, "hopper could see inventory");
        var explosion = new net.minecraft.world.level.ServerExplosion(level, null, null, null,
            Vec3.atCenterOf(pos.east()), 2.5F, false, net.minecraft.world.level.Explosion.BlockInteraction.DESTROY);
        explosion.explode();
        h.assertTrue(level.getBlockState(pos).is(Blocks.CHEST), "explosion destroyed chest");
        h.assertTrue(level.getBlockEntity(pos.east()) instanceof SignBlockEntity, "explosion destroyed sign");
        System.out.println("CHESTLOCK_SCENARIO_PASSED");
        h.succeed();
    }

    private static void line(SignBlockEntity sign, int index, String text) {
        sign.setText(sign.getText(net.minecraft.world.level.block.entity.SignTextSlot.FRONT).asMutable().setLine(index, Component.literal(text)).asImmutable(), net.minecraft.world.level.block.entity.SignTextSlot.FRONT);
    }

    public static void persistence(GameTestHelper h) {
        var owner = h.makeMockServerPlayer(false);
        var pos = chest(h, owner).east();
        var level = h.getLevel();
        var sign = (SignBlockEntity) level.getBlockEntity(pos);
        var saved = sign.saveWithFullMetadata(level.registryAccess());
        var loaded = net.minecraft.world.level.block.entity.BlockEntity.loadStatic(pos, level.getBlockState(pos), saved, level.registryAccess());
        h.assertTrue(loaded instanceof SignData data && data.chestLock$getUsers().containsValue(owner.getUUID().toString()), "lost UUID on save and reload");
        h.assertTrue(((SignData) loaded).chestLock$getUsers().equals(((SignData) sign).chestLock$getUsers()), "UUID map changed");
        System.out.println("CHESTLOCK_SCENARIO_PASSED");
        h.succeed();
    }

    public static void permissions(GameTestHelper h) {
        var owner = h.makeMockServerPlayer(false);
        var guest = h.makeMockServerPlayer(false);
        var pos = chest(h, owner);
        owner.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.OAK_SIGN));
        h.assertTrue(use(owner, pos, Direction.UP), "extra sign placement");
        var extra = (SignBlockEntity) h.getLevel().getBlockEntity(pos.above());
        line(extra, 1, guest.getName().getString());
        h.assertTrue(!use(guest, pos, Direction.NORTH), "guest should be allowed");
        h.assertTrue(deniedBreak(guest, pos.east()), "guest must not remove owner sign");
        h.assertTrue(use(guest, pos.east(), Direction.EAST), "guest must not edit owner sign");
        line(extra, 1, "");
        h.assertTrue(use(guest, pos, Direction.NORTH), "revoked guest still allowed");
        System.out.println("CHESTLOCK_SCENARIO_PASSED");
        h.succeed();
    }

    public static void doors(GameTestHelper h) {
        var owner = h.makeMockServerPlayer(false);
        var other = h.makeMockServerPlayer(false);
        var level = h.getLevel();
        var pos = h.absolutePos(new BlockPos(1,1,1));
        level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
        var door = Blocks.OAK_DOOR.defaultBlockState();
        level.setBlock(pos, door, 2);
        level.setBlock(pos.above(), door.setValue(net.minecraft.world.level.block.DoorBlock.HALF,
            net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER), 2);
        owner.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.OAK_SIGN));
        h.assertTrue(use(owner, pos, Direction.EAST), "door lock");
        h.assertTrue(use(other, pos.above(), Direction.NORTH), "upper door not protected");
        h.assertTrue(deniedBreak(other, pos.below()), "support can be removed");
        h.assertTrue(SimpleServerMod.isRedstoneProtectedBlock(level, pos.above()), "upper door redstone");
        level.setBlockAndUpdate(pos.west(), Blocks.REDSTONE_BLOCK.defaultBlockState());
        h.assertTrue(!level.getBlockState(pos).getValue(net.minecraft.world.level.block.DoorBlock.OPEN), "door opened on power");
        System.out.println("CHESTLOCK_SCENARIO_PASSED");
        h.succeed();
    }

    public static void containers(GameTestHelper h) {
        var owner = h.makeMockServerPlayer(false);
        var other = h.makeMockServerPlayer(false);
        var level = h.getLevel();
        var pos = h.absolutePos(new BlockPos(1,1,1));
        for (var block : java.util.List.of(Blocks.BARREL, Blocks.TRAPPED_CHEST, Blocks.FURNACE, Blocks.DROPPER,
                Blocks.DISPENSER, Blocks.BLAST_FURNACE, Blocks.SMOKER, Blocks.SHULKER_BOX, Blocks.BEACON, Blocks.LECTERN)) {
            level.setBlockAndUpdate(pos, block.defaultBlockState());
            owner.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.OAK_SIGN));
            h.assertTrue(use(owner, pos, Direction.UP), "sign placement " + block);
            h.assertTrue(use(other, pos, Direction.SOUTH), "outsider " + block);
            h.assertTrue(deniedBreak(other, pos), "break " + block);
            h.assertTrue(!use(owner, pos, Direction.SOUTH), "owner " + block);
            level.removeBlock(pos.above(), false);
        }
        System.out.println("CHESTLOCK_SCENARIO_PASSED");
        h.succeed();
    }

    public static void doubleChest(GameTestHelper h) {
        var owner = h.makeMockServerPlayer(false);
        var other = h.makeMockServerPlayer(false);
        var pos = chest(h, owner);
        var level = h.getLevel();
        var left = Blocks.CHEST.defaultBlockState().setValue(net.minecraft.world.level.block.ChestBlock.TYPE,
            net.minecraft.world.level.block.state.properties.ChestType.LEFT);
        var right = left.setValue(net.minecraft.world.level.block.ChestBlock.TYPE, net.minecraft.world.level.block.state.properties.ChestType.RIGHT);
        level.setBlock(pos, right, 2);
        level.setBlock(pos.west(), left, 2);
        h.assertTrue(use(other, pos.west(), Direction.UP), "second half unprotected");
        h.assertTrue(deniedBreak(other, pos.west()), "second half breakable");
        h.assertTrue(!use(owner, pos.west(), Direction.UP), "second half denied for owner");
        System.out.println("CHESTLOCK_SCENARIO_PASSED");
        h.succeed();
    }

    public static void automation(GameTestHelper h) {
        var pos = chest(h, h.makeMockServerPlayer(false));
        var level = h.getLevel();
        var chest = (net.minecraft.world.Container) level.getBlockEntity(pos);
        chest.setItem(0, new ItemStack(Items.DIAMOND));
        var state = Blocks.HOPPER.defaultBlockState();
        level.setBlockAndUpdate(pos.below(), state);
        var lower = (HopperBlockEntity) level.getBlockEntity(pos.below());
        h.assertTrue(!HopperBlockEntity.suckInItems(level, lower), "hopper extracted");
        h.assertTrue(!chest.isEmpty() && lower.isEmpty(), "lost item");
        level.setBlockAndUpdate(pos.above(), state);
        var upper = (HopperBlockEntity) level.getBlockEntity(pos.above());
        upper.setItem(0, new ItemStack(Items.EMERALD));
        HopperBlockEntity.pushItemsTick(level, pos.above(), state, upper);
        h.assertTrue(!upper.isEmpty(), "hopper inserted");
        var dispenser = Blocks.DROPPER.defaultBlockState().setValue(net.minecraft.world.level.block.DispenserBlock.FACING, Direction.EAST);
        level.setBlockAndUpdate(pos.west(), dispenser);
        var dropper = (net.minecraft.world.Container) level.getBlockEntity(pos.west());
        dropper.setItem(0, new ItemStack(Items.GOLD_INGOT));
        dispenser.tick(level, pos.west(), level.getRandom());
        h.assertTrue(!dropper.isEmpty(), "dropper inserted");
        line((SignBlockEntity) level.getBlockEntity(pos.east()), 2, "[Redstone]");
        dispenser.tick(level, pos.west(), level.getRandom());
        h.assertTrue(dropper.isEmpty(), "dropper remained locked after Redstone");
        h.assertTrue(HopperBlockEntity.suckInItems(level, lower), "Redstone override ignored");
        h.assertTrue(!lower.isEmpty(), "no item after override");
        System.out.println("CHESTLOCK_SCENARIO_PASSED");
        h.succeed();
    }
}
