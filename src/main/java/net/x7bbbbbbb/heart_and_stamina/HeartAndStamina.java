package net.x7bbbbbbb.heart_and_stamina;

import net.fabricmc.api.ModInitializer;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.x7bbbbbbb.heart_and_stamina.block.HeartAndStaminaBlocks;
import net.x7bbbbbbb.heart_and_stamina.config.HeartAndStaminaConfig;
import net.x7bbbbbbb.heart_and_stamina.item.HeartItems;
import net.x7bbbbbbb.heart_and_stamina.item.StaminaItems;
import net.x7bbbbbbb.heart_and_stamina.util.LootTableModifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.x7bbbbbbb.heart_and_stamina.world.ModWorldgenTypes;
import net.x7bbbbbbb.heart_and_stamina.world.gen.ModWorldGeneration;
import org.jetbrains.annotations.Nullable;

public class HeartAndStamina implements ModInitializer {
    public static final String MOD_ID = "heart_and_stamina";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final HeartAndStaminaConfig CONFIG = HeartAndStaminaConfig.createAndLoad();
    // Modifiers
    public static final Identifier HEALTH_MODIFIER_ID = Identifier.of(MOD_ID, "health");
    public static final Identifier STAMINA_MODIFIER_ID = Identifier.of(MOD_ID, "stamina");

    public static Identifier AVAILABLE_MAX_STAMINA_ID = null;
    public static Boolean AERIALHELL_AVAILABLE = false;
    public static Boolean DEEPERDARKER_AVAILABLE = false;
    public static Boolean ENDERSCAPE_AVAILABLE = false;
    public static Boolean TERRALITH_AVAILABLE = false;
    public static Boolean ETERNAL_STARLIGHT_AVAILABLE = false;

    @Nullable
    public static EntityAttributeInstance getStaminaAttribute(PlayerEntity player) {
        if (AVAILABLE_MAX_STAMINA_ID == null) {
            return null;
        }
        return Registries.ATTRIBUTE.getEntry(AVAILABLE_MAX_STAMINA_ID).map(player::getAttributeInstance).orElse(null);
    }

    @Override
    public void onInitialize() {
        ModWorldgenTypes.register();
        if (FabricLoader.getInstance().isModLoaded("staminafortweakers")) {
            AVAILABLE_MAX_STAMINA_ID = Identifier.of("staminafortweakers", "generic.max_stamina");
        }
        if (FabricLoader.getInstance().isModLoaded("aerialhell")) {
            AERIALHELL_AVAILABLE = true;
        }
        if (FabricLoader.getInstance().isModLoaded("deeperdarker")) {
            DEEPERDARKER_AVAILABLE = true;
        }
        if (FabricLoader.getInstance().isModLoaded("enderscape")) {
            ENDERSCAPE_AVAILABLE = true;
        }
        if (FabricLoader.getInstance().isModLoaded("terralith")) {
            TERRALITH_AVAILABLE = true;
        }
        if (FabricLoader.getInstance().isModLoaded("eternal_starlight")) {
            ETERNAL_STARLIGHT_AVAILABLE = true;
        }
        HeartItems.registerModItems();
        StaminaItems.registerModItems();
        HeartAndStaminaBlocks.registerBlocks();
        LootTableModifier.modifyLootTables();
        if (CONFIG.generateCrystals()) {
            ModWorldGeneration.generateModWorldGen();
        }
        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if (!(entity instanceof PlayerEntity player))
                return;
            var attr1 = player.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
            if (attr1 != null && !attr1.hasModifier(HEALTH_MODIFIER_ID)) {
                final var health = CONFIG.baseHealth();

                EntityAttributeModifier modifier = new EntityAttributeModifier(HEALTH_MODIFIER_ID, health - 20,
                        EntityAttributeModifier.Operation.ADD_VALUE);
                attr1.addPersistentModifier(modifier);
                player.setHealth(health);
            }
            var attr2 = getStaminaAttribute(player);
            if (attr2 != null && !attr2.hasModifier(STAMINA_MODIFIER_ID)) {
                final var stamina = CONFIG.baseStamina();

                EntityAttributeModifier modifier = new EntityAttributeModifier(STAMINA_MODIFIER_ID, stamina - 100,
                        EntityAttributeModifier.Operation.ADD_VALUE);
                attr2.addPersistentModifier(modifier);
            }
        });

        ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, alive) -> {
            var oldAttr1 = oldPlayer.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
            var newAttr1 = newPlayer.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);

            final var oldModifier1 = oldAttr1 != null ? oldAttr1.getModifier(HEALTH_MODIFIER_ID) : null;
            if (oldModifier1 != null && newAttr1 != null) {
                double newValue;
                if (alive) {
                    newValue = oldModifier1.value();
                } else {
                    newValue = oldModifier1.value() - CONFIG.deathHealthDecrement();
                }
                if (newValue < CONFIG.baseHealth() - 20) {
                    newValue = CONFIG.baseHealth() - 20;
                }
                int maxHealth = (int) newValue + 20;
                EntityAttributeModifier newModifier = new EntityAttributeModifier(
                        HEALTH_MODIFIER_ID,
                        newValue,
                        EntityAttributeModifier.Operation.ADD_VALUE
                );
                newAttr1.overwritePersistentModifier(newModifier);
                newPlayer.setHealth(maxHealth);
            }

            var oldAttr2 = getStaminaAttribute(oldPlayer);
            var newAttr2 = getStaminaAttribute(newPlayer);
            final var oldModifier2 = oldAttr2 != null ? oldAttr2.getModifier(STAMINA_MODIFIER_ID) : null;
            if (oldModifier2 != null && newAttr2 != null) {
                {
                    double newValue;
                    if (alive) {
                        newValue = oldModifier2.value();
                    } else {
                        newValue = oldModifier2.value() - CONFIG.deathStaminaDecrement();
                    }
                    if (newValue < CONFIG.baseStamina() - 100) {
                        newValue = CONFIG.baseStamina() - 100;
                    }
                    EntityAttributeModifier newModifier = new EntityAttributeModifier(
                            STAMINA_MODIFIER_ID,
                            newValue,
                            EntityAttributeModifier.Operation.ADD_VALUE
                    );
                    newAttr2.overwritePersistentModifier(newModifier);
                }
            }
        });
    }
}