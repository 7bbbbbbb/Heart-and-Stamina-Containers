package net.x7bbbbbbb.heart_and_stamina.util;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ItemStackParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;

public final class ItemBreakParticles {
    private static final int COUNT = 5;
    private static final float TO_RADIANS = (float) (Math.PI / 180.0);

    private ItemBreakParticles() {
    }

    public static void spawn(PlayerEntity player, ItemStack stack) {
        if (!(player.getWorld() instanceof ServerWorld world)) return;

        // Copy: the original stack may be empty by the time the packet is encoded
        ItemStackParticleEffect particle = new ItemStackParticleEffect(ParticleTypes.ITEM, stack.copyWithCount(1));
        Random random = player.getRandom();
        float pitch = -player.getPitch() * TO_RADIANS;
        float yaw = -player.getYaw() * TO_RADIANS;

        for (int i = 0; i < COUNT; i++) {
            Vec3d velocity = new Vec3d((random.nextFloat() - 0.5) * 0.1, random.nextFloat() * 0.1 + 0.1, 0.0)
                    .rotateX(pitch)
                    .rotateY(yaw);
            Vec3d pos = new Vec3d((random.nextFloat() - 0.5) * 0.3, -random.nextFloat() * 0.6 - 0.3, 0.6)
                    .rotateX(pitch)
                    .rotateY(yaw)
                    .add(player.getX(), player.getEyeY(), player.getZ());

            // A count of 0 makes the offsets act as the particle's velocity
            world.spawnParticles(particle, pos.x, pos.y, pos.z, 0,
                    velocity.x, velocity.y + 0.05, velocity.z, 1.0);
        }
    }
}
