package archives.tater.phantasmicflight;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;

import com.mojang.serialization.Codec;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;

public class PhantasmicFlightAttachments {
    public static final AttachmentType<CompoundTag> PHANTOM_DATA = AttachmentRegistry.create(PhantasmicFlight.id("phantom_data"), builder -> builder
            .persistent(CompoundTag.CODEC)
            .syncWith(ByteBufCodecs.COMPOUND_TAG, AttachmentSyncPredicate.all())
    );

    public static final AttachmentType<Integer> PHANTOMS_SPAWNED = AttachmentRegistry.create(PhantasmicFlight.id("phantoms_spawned"), builder -> builder
            .persistent(Codec.intRange(0, Integer.MAX_VALUE))
            .copyOnDeath()
    );
    public static final AttachmentType<Integer> PHANTOM_COOLDOWN = AttachmentRegistry.create(PhantasmicFlight.id("phantom_cooldown"), builder -> builder
            .persistent(Codec.intRange(0, Integer.MAX_VALUE))
            .copyOnDeath()
    );

    public static final AttachmentType<Phantom> CACHED_PHANTOM = AttachmentRegistry.create(PhantasmicFlight.id("cached_phantom"));

    public static void setPhantom(AttachmentTarget target, Phantom phantom) {
        try (var logging = new ProblemReporter.ScopedCollector(phantom.problemPath(), PhantasmicFlight.LOGGER)) {
            var writeView = TagValueOutput.createWithContext(logging, phantom.registryAccess());
            phantom.saveWithoutId(writeView);
            target.setAttached(PHANTOM_DATA, writeView.buildResult());
        }
    }

    private static @Nullable Phantom createPhantom(CompoundTag data, Level level) {
        var phantom = EntityTypes.PHANTOM.create(level, EntitySpawnReason.NATURAL);
        if (phantom == null) return null;
        try (var logging = new ProblemReporter.ScopedCollector(phantom.problemPath(), PhantasmicFlight.LOGGER)) {
            phantom.load(TagValueInput.create(logging, level.registryAccess(), data));
        }
        return phantom;
    }

    public static @Nullable Phantom getPhantom(AttachmentTarget target, Level level) {
        var phantomData = target.getAttached(PHANTOM_DATA);
        if (phantomData == null) return null;
        if (target.hasAttached(CACHED_PHANTOM)) return target.getAttached(CACHED_PHANTOM);
        var phantom = createPhantom(phantomData, level);
        target.setAttached(CACHED_PHANTOM, phantom);
        return phantom;
    }

    public static @Nullable Phantom getPhantom(Entity entity) {
        return getPhantom(entity, entity.level());
    }

    public static void increaseAmount(AttachmentTarget target) {
        target.setAttached(PHANTOMS_SPAWNED, target.getAttachedOrElse(PHANTOMS_SPAWNED, 0) + 1);
    }

    public static void setCooldown(AttachmentTarget target) {
        target.setAttached(PHANTOM_COOLDOWN, 20 * PhantasmicFlight.CONFIG.server.spawnCooldown);
    }

    public static void tickAttachments(ServerPlayer player) {
        int cooldown = player.getAttachedOrElse(PHANTOM_COOLDOWN, 0);
        if (cooldown > 0) {
            player.setAttached(PHANTOM_COOLDOWN, cooldown - 1);
        }

        var phantomData = player.getAttached(PHANTOM_DATA);
        if (phantomData == null || (player.isAlive() && player.isFallFlying() && PhantasmicFlight.canWearPhantom(player))) return;

        player.removeAttached(PHANTOM_DATA);
        var level = player.level();
        var phantom = createPhantom(phantomData, level);
        if (phantom == null) return;

        phantom.setPos(player.position());
        phantom.setDeltaMovement(Vec3.ZERO);
        level.addFreshEntity(phantom);
        phantom.hurtServer(level, player.damageSources().playerAttack(player), Float.MAX_VALUE);
    }

    public static void register() {
    }
}
