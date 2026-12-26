package net.x7bbbbbbb.heart_and_stamina.world;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.world.gen.GenerationStep;
import net.x7bbbbbbb.heart_and_stamina.HeartAndStamina;

public final class ModWorldgenTypes {
    private ModWorldgenTypes() {
    }

    public static void register() {
        Identifier id = Identifier.of(HeartAndStamina.MOD_ID, "crystals");
        Registry.register(Registries.FEATURE, id, new CrystalFeature());
        BiomeModifications.addFeature(BiomeSelectors.all(), GenerationStep.Feature.UNDERGROUND_DECORATION,
                RegistryKey.of(RegistryKeys.PLACED_FEATURE, id));
    }
}
