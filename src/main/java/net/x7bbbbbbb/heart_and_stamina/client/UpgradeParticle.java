package net.x7bbbbbbb.heart_and_stamina.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.block.Blocks;
import net.x7bbbbbbb.heart_and_stamina.item.StaminaItems;
import net.x7bbbbbbb.heart_and_stamina.particle.UpgradeParticleOptions;

public class UpgradeParticle extends SpriteBillboardParticle {
    private static final int LIFETIME = 28; // ticks
    private static final float OUT_END = 0.4f;     // fully spread at this fraction of the lifetime
    private static final float RETURN_START = 0.55f;

    private final Entity target;
    private final double dirX, dirY, dirZ;
    private final double radius;

    public UpgradeParticle(ClientWorld world, double x, double y, double z, UpgradeParticleOptions options) {
        super(world, x, y, z);
        this.target = world.getEntityById(options.entityId());
        this.setSprite(MinecraftClient.getInstance().getBlockRenderManager().getModels()
                .getModelParticleSprite(Blocks.SNOW_BLOCK.getDefaultState()));
        // Snow is nearly white, so the tint below gives the final colour
        if (options.stack().isOf(StaminaItems.STAMINA_CONTAINER)) {
            this.setColor(0.1f, 0.9f, 0.2f);
        } else {
            this.setColor(0.9f, 0.05f, 0.1f);
        }

        // Random direction on a sphere, flattened so fewer squares sink into the floor
        double gx = this.random.nextGaussian();
        double gy = this.random.nextGaussian();
        double gz = this.random.nextGaussian();
        double length = Math.max(1.0E-4, Math.sqrt(gx * gx + gy * gy + gz * gz));
        this.dirX = gx / length;
        this.dirY = gy / length * 0.6;
        this.dirZ = gz / length;
        this.radius = 1.3 + this.random.nextDouble() * 0.6;

        this.maxAge = LIFETIME;
        this.scale = 0.04f;
        this.collidesWithWorld = false;

        if (this.target != null) {
            this.setPos(this.target.getX(), this.target.getY() + this.target.getHeight() * 0.5, this.target.getZ());
            this.prevPosX = this.x;
            this.prevPosY = this.y;
            this.prevPosZ = this.z;
        }
    }

    @Override
    public void tick() {
        this.prevPosX = this.x;
        this.prevPosY = this.y;
        this.prevPosZ = this.z;

        if (this.target == null || this.target.isRemoved() || this.age++ >= this.maxAge) {
            this.markDead();
            return;
        }

        float progress = (float) this.age / this.maxAge;
        double distance = this.radius * spread(progress);
        double angle = progress * Math.PI * 1.5; // swirl around the player
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);

        this.setPos(
                this.target.getX() + (this.dirX * cos - this.dirZ * sin) * distance,
                this.target.getY() + this.target.getHeight() * 0.5 + this.dirY * distance,
                this.target.getZ() + (this.dirX * sin + this.dirZ * cos) * distance);
    }

    private static double spread(float progress) {
        if (progress < OUT_END) {
            double remaining = 1.0 - progress / OUT_END;
            return 1.0 - remaining * remaining * remaining;
        }
        if (progress < RETURN_START) return 1.0;
        double returned = (progress - RETURN_START) / (1.0 - RETURN_START);
        return 1.0 - returned * returned * returned;
    }

    @Override
    public ParticleTextureSheet getType() {
        return ParticleTextureSheet.TERRAIN_SHEET;
    }

    // Full brightness so the squares seem to glow
    @Override
    public int getBrightness(float tickDelta) {
        return 0xF000F0;
    }

    // Every corner samples the same texel, so the quad renders as one flat colour
    @Override
    protected float getMinU() {
        return this.sprite.getFrameU(0.5f);
    }

    @Override
    protected float getMaxU() {
        return this.sprite.getFrameU(0.5f);
    }

    @Override
    protected float getMinV() {
        return this.sprite.getFrameV(0.5f);
    }

    @Override
    protected float getMaxV() {
        return this.sprite.getFrameV(0.5f);
    }
}
