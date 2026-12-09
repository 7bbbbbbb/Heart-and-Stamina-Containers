package net.x7bbbbbbb.heart_and_stamina.world;

import net.minecraft.registry.Registerable;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;
import net.minecraft.world.gen.YOffset;
import net.minecraft.world.gen.feature.ConfiguredFeature;
import net.minecraft.world.gen.feature.PlacedFeature;
import net.minecraft.world.gen.placementmodifier.BiomePlacementModifier;
import net.minecraft.world.gen.placementmodifier.PlacementModifier;
import net.minecraft.world.gen.placementmodifier.RarityFilterPlacementModifier;
import net.x7bbbbbbb.heart_and_stamina.HeartAndStamina;
import net.x7bbbbbbb.heart_and_stamina.world.placement.CaveFloorPlacementModifier;

import java.util.List;

import static java.lang.Math.abs;

public class ModPlacedFeatures {
    public static final RegistryKey<PlacedFeature> HEALTH_CRYSTAL_BLOCK_PLACED_KEY = registerKey("health_crystal_block_placed");
    public static final RegistryKey<PlacedFeature> EXTRA_1_HEALTH_CRYSTAL_BLOCK_PLACED_KEY = registerKey("health_crystal_block_placed_extra_1");
    public static final RegistryKey<PlacedFeature> EXTRA_2_HEALTH_CRYSTAL_BLOCK_PLACED_KEY = registerKey("health_crystal_block_placed_extra_2");
    public static final RegistryKey<PlacedFeature> EXTRA_3_HEALTH_CRYSTAL_BLOCK_PLACED_KEY = registerKey("health_crystal_block_placed_extra_3");
    public static final RegistryKey<PlacedFeature> EXTRA_4_HEALTH_CRYSTAL_BLOCK_PLACED_KEY = registerKey("health_crystal_block_placed_extra_4");
    public static final RegistryKey<PlacedFeature> STAMINA_CRYSTAL_BLOCK_PLACED_KEY = registerKey("stamina_crystal_block_placed");
    public static final RegistryKey<PlacedFeature> EXTRA_1_STAMINA_CRYSTAL_BLOCK_PLACED_KEY = registerKey("stamina_crystal_block_placed_extra_1");
    public static final RegistryKey<PlacedFeature> EXTRA_2_STAMINA_CRYSTAL_BLOCK_PLACED_KEY = registerKey("stamina_crystal_block_placed_extra_2");
    public static final RegistryKey<PlacedFeature> EXTRA_3_STAMINA_CRYSTAL_BLOCK_PLACED_KEY = registerKey("stamina_crystal_block_placed_extra_3");
    public static final RegistryKey<PlacedFeature> EXTRA_4_STAMINA_CRYSTAL_BLOCK_PLACED_KEY = registerKey("stamina_crystal_block_placed_extra_4");

    // "Rarity N": roughly one crystal per N chunks that contain a valid floor
    private static final int RARITY_OVERWORLD = abs(HeartAndStamina.CONFIG.nestedGenConfig.rarityOverworld());
    private static final int RARITY_NETHER = abs(HeartAndStamina.CONFIG.nestedGenConfig.rarityNether());
    private static final int RARITY_END = abs(HeartAndStamina.CONFIG.nestedGenConfig.rarityEnd());
    private static final int RARITY_OTHERSIDE = abs(HeartAndStamina.CONFIG.nestedGenConfig.rarityOtherside());
    private static final int RARITY_SKYLANDS = abs(HeartAndStamina.CONFIG.nestedGenConfig.raritySkylands());
    private static final int COLUMNS = CaveFloorPlacementModifier.DEFAULT_COLUMNS;

    public static void bootstrap(Registerable<PlacedFeature> context) {
        var configuredFeatures = context.getRegistryLookup(RegistryKeys.CONFIGURED_FEATURE);
        RegistryEntry<ConfiguredFeature<?, ?>> health = configuredFeatures.getOrThrow(ModConfiguredFeatures.HEALTH_CRYSTAL_BLOCK_KEY);
        RegistryEntry<ConfiguredFeature<?, ?>> stamina = configuredFeatures.getOrThrow(ModConfiguredFeatures.STAMINA_CRYSTAL_BLOCK_KEY);

        YOffset bottom = YOffset.BOTTOM;

        crystal(context, HEALTH_CRYSTAL_BLOCK_PLACED_KEY, health, RARITY_OVERWORLD, bottom, YOffset.fixed(40));
        crystal(context, EXTRA_1_HEALTH_CRYSTAL_BLOCK_PLACED_KEY, health, RARITY_NETHER, YOffset.fixed(0), YOffset.fixed(128));
        crystal(context, EXTRA_2_HEALTH_CRYSTAL_BLOCK_PLACED_KEY, health, RARITY_END, YOffset.fixed(0), YOffset.fixed(256));
        crystal(context, EXTRA_3_HEALTH_CRYSTAL_BLOCK_PLACED_KEY, health, RARITY_OTHERSIDE, YOffset.fixed(0), YOffset.fixed(128));
        crystal(context, EXTRA_4_HEALTH_CRYSTAL_BLOCK_PLACED_KEY, health, RARITY_SKYLANDS, YOffset.fixed(200), YOffset.fixed(275));

        crystal(context, STAMINA_CRYSTAL_BLOCK_PLACED_KEY, stamina, RARITY_OVERWORLD, bottom, YOffset.fixed(40));
        crystal(context, EXTRA_1_STAMINA_CRYSTAL_BLOCK_PLACED_KEY, stamina, RARITY_NETHER, YOffset.fixed(0), YOffset.fixed(128));
        crystal(context, EXTRA_2_STAMINA_CRYSTAL_BLOCK_PLACED_KEY, stamina, RARITY_END, YOffset.fixed(0), YOffset.fixed(256));
        crystal(context, EXTRA_3_STAMINA_CRYSTAL_BLOCK_PLACED_KEY, stamina, RARITY_OTHERSIDE, YOffset.fixed(0), YOffset.fixed(128));
        crystal(context, EXTRA_4_STAMINA_CRYSTAL_BLOCK_PLACED_KEY, stamina, RARITY_SKYLANDS, YOffset.fixed(200), YOffset.fixed(275));
    }

    private static void crystal(Registerable<PlacedFeature> context, RegistryKey<PlacedFeature> key,
                                RegistryEntry<ConfiguredFeature<?, ?>> feature, int rarity, YOffset min, YOffset max) {
        List<PlacementModifier> modifiers = List.of(
                RarityFilterPlacementModifier.of(rarity),
                new CaveFloorPlacementModifier(min, max, COLUMNS),
                BiomePlacementModifier.of() // Only place in biomes this feature was added to
        );
        context.register(key, new PlacedFeature(feature, modifiers));
    }

    public static RegistryKey<PlacedFeature> registerKey(String name) {
        return RegistryKey.of(RegistryKeys.PLACED_FEATURE, Identifier.of(HeartAndStamina.MOD_ID, name));
    }
}
