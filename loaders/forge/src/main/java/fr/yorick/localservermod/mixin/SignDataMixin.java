package fr.yorick.localservermod.mixin;

import com.mojang.serialization.Codec;
import fr.yorick.localservermod.SignData;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.Map;

@Mixin(SignBlockEntity.class)
abstract class SignDataMixin implements SignData {
    @Unique private static final String chestLock$key = "local_server_mod:sign_user_uuids";
    @Unique private static final Codec<Map<String, String>> chestLock$codec =
        Codec.unboundedMap(Codec.STRING, Codec.STRING);
    @Unique private Map<String, String> chestLock$users = Map.of();

    public Map<String, String> chestLock$getUsers() { return chestLock$users; }
    public void chestLock$setUsers(Map<String, String> users) { chestLock$users = Map.copyOf(users); }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void chestLock$save(ValueOutput output, CallbackInfo ci) {
        if (!chestLock$users.isEmpty()) output.store(chestLock$key, chestLock$codec, chestLock$users);
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void chestLock$load(ValueInput input, CallbackInfo ci) {
        chestLock$users = input.read(chestLock$key, chestLock$codec)
            .or(() -> input.child("fabric:attachments").flatMap(data -> data.read(chestLock$key, chestLock$codec)))
            .orElse(Map.of());
    }
}
