package net.x7bbbbbbb.heart_and_stamina.world;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;
import net.x7bbbbbbb.heart_and_stamina.HeartAndStamina;
import net.x7bbbbbbb.heart_and_stamina.block.HeartAndStaminaBlocks;
import net.x7bbbbbbb.heart_and_stamina.config.CrystalSpawnConfig;

import java.util.List;

public class CrystalFeature extends Feature<DefaultFeatureConfig> {
    public CrystalFeature() {
        super(DefaultFeatureConfig.CODEC);
    }

    @Override
    public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
        if (!HeartAndStamina.CONFIG.generateCrystals()) return false;

        StructureWorldAccess world = context.getWorld();
        BlockPos origin = context.getOrigin();
        Random random = context.getRandom();
        Identifier dimension = world.toServerWorld().getRegistryKey().getValue();
        boolean placedAny = false;

        for (CrystalSpawnConfig.Entry entry : CrystalSpawnConfig.entries()) {
            if (entry.dimension() != null && !entry.dimension().equals(dimension)) continue;

            for (Identifier blockId : entry.blocks()) {
                Block block = Registries.BLOCK.getOrEmpty(blockId).orElse(null);
                if (block == null) continue;
                if (block == HeartAndStaminaBlocks.STAMINA_CRYSTAL_BLOCK
                        && HeartAndStamina.AVAILABLE_MAX_STAMINA_ID == null) continue;
                if (random.nextInt(entry.rarity()) != 0) continue;

                BlockPos pos = findFloor(world, random, origin, entry);
                if (pos == null || !biomeMatches(world.getBiome(pos), entry)) continue;
                placedAny |= placeCrystal(world, pos, block);
            }
        }
        return placedAny;
    }

    private static BlockPos findFloor(StructureWorldAccess world, Random random, BlockPos origin, CrystalSpawnConfig.Entry entry) {
        int bottom = world.getBottomY();
        int top = bottom + world.getHeight(); // exclusive
        int minY = entry.minY() == null ? bottom : Math.max(entry.minY(), bottom);
        int maxY = entry.maxY() == null ? top - 2 : Math.min(entry.maxY(), top - 2);
        if (minY > maxY) return null;

        int span = maxY - minY + 1;
        int chunkMinX = origin.getX() & ~15;
        int chunkMinZ = origin.getZ() & ~15;
        BlockPos.Mutable above = new BlockPos.Mutable();
        BlockPos.Mutable floor = new BlockPos.Mutable();

        for (int column = 0; column < entry.columns(); column++) {
            int x = chunkMinX + random.nextInt(16);
            int z = chunkMinZ + random.nextInt(16);
            int startY = minY + random.nextInt(span);

            for (int step = 0; step < span; step++) {
                int y = startY - step;
                if (y < minY) y += span;

                above.set(x, y + 1, z);
                BlockState open = world.getBlockState(above);
                if (!open.isAir() && !open.isOf(Blocks.WATER)) continue;

                floor.set(x, y, z);
                if (world.getBlockState(floor).isSideSolidFullSquare(world, floor, Direction.UP)) {
                    return above.toImmutable();
                }
            }
        }
        return null;
    }

    private static boolean biomeMatches(RegistryEntry<Biome> biome, CrystalSpawnConfig.Entry entry) {
        if (contains(entry.excludedBiomes(), biome)) return false;
        return entry.biomes().isEmpty() || contains(entry.biomes(), biome);
    }

    private static boolean contains(List<CrystalSpawnConfig.BiomeRef> refs, RegistryEntry<Biome> biome) {
        for (CrystalSpawnConfig.BiomeRef ref : refs) {
            boolean match = ref.tag()
                    ? biome.isIn(TagKey.of(RegistryKeys.BIOME, ref.id()))
                    : biome.matchesKey(RegistryKey.of(RegistryKeys.BIOME, ref.id()));
            if (match) return true;
        }
        return false;
    }

    private static boolean placeCrystal(StructureWorldAccess world, BlockPos pos, Block block) {
        BlockState state = block.getDefaultState();
        if (state.contains(Properties.WATERLOGGED)) {
            state = state.with(Properties.WATERLOGGED, world.getFluidState(pos).isIn(FluidTags.WATER));
        }
        if (!state.canPlaceAt(world, pos)) return false;
        world.setBlockState(pos, state, Block.NOTIFY_LISTENERS);
        return true;
    }
}
