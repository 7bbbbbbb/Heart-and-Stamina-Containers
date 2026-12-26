package net.x7bbbbbbb.heart_and_stamina;

import net.x7bbbbbbb.heart_and_stamina.client.UpgradeParticle;
import net.x7bbbbbbb.heart_and_stamina.particle.ModParticles;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Text;
import net.x7bbbbbbb.heart_and_stamina.block.HeartAndStaminaBlocks;

public class HeartAndStaminaClient implements ClientModInitializer {
    private static final int DEFAULT_COLOR = 0x00FF00;

    private static RegistryEntry<EntityAttribute> staminaAttribute;
    private static String lastColorString;
    private static int parsedColor = DEFAULT_COLOR;

    @Override
    public void onInitializeClient() {
        ParticleFactoryRegistry.getInstance().register(ModParticles.UPGRADE,
                (options, world, x, y, z, vx, vy, vz) -> HeartAndStamina.CONFIG.showUpgradeParticles()
                        ? new UpgradeParticle(world, x, y, z, options)
                        : null);

        BlockRenderLayerMap.INSTANCE.putBlock(HeartAndStaminaBlocks.HEALTH_CRYSTAL_BLOCK, RenderLayer.getCutout());
        BlockRenderLayerMap.INSTANCE.putBlock(HeartAndStaminaBlocks.STAMINA_CRYSTAL_BLOCK, RenderLayer.getCutout());

        if (HeartAndStamina.AVAILABLE_MAX_STAMINA_ID != null) {
            HudRenderCallback.EVENT.register((drawContext, tickCounter) -> renderStaminaHud(drawContext));
        }
    }

    private static void renderStaminaHud(DrawContext drawContext) {
        if (!HeartAndStamina.CONFIG.showStaminaValueHUD()) return;
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;
        if (player == null || client.options.hudHidden || client.currentScreen != null) return;
        if (player.isCreative() || player.isSpectator()) return;

        if (staminaAttribute == null) {
            staminaAttribute = Registries.ATTRIBUTE.getEntry(HeartAndStamina.AVAILABLE_MAX_STAMINA_ID).orElse(null);
            if (staminaAttribute == null) return;
        }
        EntityAttributeInstance attribute = player.getAttributeInstance(staminaAttribute);
        if (attribute == null) return;

        int x = (drawContext.getScaledWindowWidth() / 2) + HeartAndStamina.CONFIG.nestedHUDConfig.xOffset();
        int y = drawContext.getScaledWindowHeight() + HeartAndStamina.CONFIG.nestedHUDConfig.yOffset();

        drawContext.drawText(
                client.textRenderer,
                Text.literal(Long.toString(Math.round(attribute.getValue()))),
                x, y,
                getTextColor(),
                true
        );
    }

    private static int getTextColor() {
        String configured = HeartAndStamina.CONFIG.nestedHUDConfig.textColor();
        if (!configured.equals(lastColorString)) {
            lastColorString = configured;
            try {
                parsedColor = Integer.parseInt(configured.replace("#", "").trim(), 16);
            } catch (NumberFormatException e) {
                HeartAndStamina.LOGGER.warn("[Heart and Stamina] Invalid HUD text colour '{}', using default.", configured);
                parsedColor = DEFAULT_COLOR;
            }
        }
        return parsedColor;
    }
}
