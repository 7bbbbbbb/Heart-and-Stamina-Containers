package net.x7bbbbbbb.heart_and_stamina.particle;

import com.mojang.serialization.MapCodec;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.particle.ParticleType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.x7bbbbbbb.heart_and_stamina.HeartAndStamina;

public final class ModParticles {
    private static final int COUNT = 16;

    public static final ParticleType<UpgradeParticleOptions> UPGRADE = new ParticleType<>(false) {
        @Override
        public MapCodec<UpgradeParticleOptions> getCodec() {
            return UpgradeParticleOptions.CODEC;
        }

        @Override
        public PacketCodec<? super RegistryByteBuf, UpgradeParticleOptions> getPacketCodec() {
            return UpgradeParticleOptions.PACKET_CODEC;
        }
    };

    private ModParticles() {
    }

    public static void register() {
        Registry.register(Registries.PARTICLE_TYPE, Identifier.of(HeartAndStamina.MOD_ID, "upgrade"), UPGRADE);
    }

    /** Sent from the server so everyone nearby sees it. */
    public static void spawnUpgrade(PlayerEntity player, ItemStack stack) {
        if (!(player.getWorld() instanceof ServerWorld world)) return;

        // Copy: the original stack may be empty by the time the packet is encoded
        world.spawnParticles(new UpgradeParticleOptions(stack.copyWithCount(1), player.getId()),
                player.getX(), player.getY() + player.getHeight() * 0.5, player.getZ(),
                COUNT, 0.0, 0.0, 0.0, 0.0);
    }

}
