package net.x7bbbbbbb.heart_and_stamina.particle;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleType;

public record UpgradeParticleOptions(ItemStack stack, int entityId) implements ParticleEffect {
    public static final MapCodec<UpgradeParticleOptions> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ItemStack.CODEC.fieldOf("item").forGetter(UpgradeParticleOptions::stack),
            Codec.INT.fieldOf("entity").forGetter(UpgradeParticleOptions::entityId)
    ).apply(instance, UpgradeParticleOptions::new));

    public static final PacketCodec<RegistryByteBuf, UpgradeParticleOptions> PACKET_CODEC = PacketCodec.tuple(
            ItemStack.PACKET_CODEC, UpgradeParticleOptions::stack,
            PacketCodecs.VAR_INT, UpgradeParticleOptions::entityId,
            UpgradeParticleOptions::new);

    @Override
    public ParticleType<UpgradeParticleOptions> getType() {
        return ModParticles.UPGRADE;
    }
}
