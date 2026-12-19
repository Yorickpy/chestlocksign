package fr.yorick.localservermod;

import java.util.UUID;
import net.minecraft.core.BlockPos;

public interface ShopLink {
    BlockPos chestLock$stockPos();
    UUID chestLock$ownerId();
}
