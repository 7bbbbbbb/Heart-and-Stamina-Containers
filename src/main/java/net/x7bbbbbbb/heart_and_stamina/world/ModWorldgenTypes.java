package net.x7bbbbbbb.heart_and_stamina.world;

import com.mojang.serialization.MapCodec;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.SimpleBlockFeatureConfig;
import net.minecraft.world.gen.placementmodifier.PlacementModifier;
import net.minecraft.world.gen.placementmodifier.PlacementModifierType;
import net.x7bbbbbbb.heart_and_stamina.HeartAndStamina;
import net.x7bbbbbbb.heart_and_stamina.world.feature.CrystalClusterFeature;
import net.x7bbbbbbb.heart_and_stamina.world.placement.CaveFloorPlacementModifier;

public final class ModWorldgenTypes {
    public static final Feature<SimpleBlockFeatureConfig> CRYSTAL_CLUSTER = Registry.register(
            Registries.FEATURE,
            Identifier.of(HeartAndStamina.MOD_ID, "crystal_cluster"),
            new CrystalClusterFeature());

    public static final PlacementModifierType<CaveFloorPlacementModifier> CAVE_FLOOR_SEARCH =
            registerModifier("cave_floor_search", CaveFloorPlacementModifier.CODEC);

    private ModWorldgenTypes() {
    }

    public static void register() {
    }

    private static <P extends PlacementModifier> PlacementModifierType<P> registerModifier(String name, MapCodec<P> codec) {
        PlacementModifierType<P> type = () -> codec;
        return Registry.register(Registries.PLACEMENT_MODIFIER_TYPE, Identifier.of(HeartAndStamina.MOD_ID, name), type);
    }
}
