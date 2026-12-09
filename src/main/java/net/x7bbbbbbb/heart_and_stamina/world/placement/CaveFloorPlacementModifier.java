package net.x7bbbbbbb.heart_and_stamina.world.placement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.YOffset;
import net.minecraft.world.gen.feature.FeaturePlacementContext;
import net.minecraft.world.gen.placementmodifier.PlacementModifier;
import net.minecraft.world.gen.placementmodifier.PlacementModifierType;
import net.x7bbbbbbb.heart_and_stamina.world.ModWorldgenTypes;

import java.util.stream.Stream;

public final class CaveFloorPlacementModifier extends PlacementModifier {
    public static final int DEFAULT_COLUMNS = 24;

    public static final MapCodec<CaveFloorPlacementModifier> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            YOffset.OFFSET_CODEC.fieldOf("min_inclusive").forGetter(modifier -> modifier.minInclusive),
            YOffset.OFFSET_CODEC.fieldOf("max_inclusive").forGetter(modifier -> modifier.maxInclusive),
            Codec.intRange(1, 256).optionalFieldOf("columns", DEFAULT_COLUMNS).forGetter(modifier -> modifier.columns)
    ).apply(instance, CaveFloorPlacementModifier::new));

    private final YOffset minInclusive;
    private final YOffset maxInclusive;
    private final int columns;

    public CaveFloorPlacementModifier(YOffset minInclusive, YOffset maxInclusive, int columns) {
        this.minInclusive = minInclusive;
        this.maxInclusive = maxInclusive;
        this.columns = columns;
    }

    @Override
    public Stream<BlockPos> getPositions(FeaturePlacementContext context, Random random, BlockPos origin) {
        StructureWorldAccess world = context.getWorld();
        int bottom = world.getBottomY();
        int top = bottom + world.getHeight(); // exclusive

        int minY = Math.max(this.minInclusive.getY(context), bottom);
        int maxY = Math.min(this.maxInclusive.getY(context), top - 2);
        if (minY > maxY) {
            return Stream.empty();
        }
        int span = maxY - minY + 1;
        int chunkMinX = origin.getX() & ~15;
        int chunkMinZ = origin.getZ() & ~15;

        BlockPos.Mutable above = new BlockPos.Mutable();
        BlockPos.Mutable floor = new BlockPos.Mutable();

        for (int column = 0; column < this.columns; column++) {
            int x = chunkMinX + random.nextInt(16);
            int z = chunkMinZ + random.nextInt(16);
            int startY = minY + random.nextInt(span);

            for (int step = 0; step < span; step++) {
                int y = startY - step;
                if (y < minY) {
                    y += span;
                }
                above.set(x, y + 1, z);
                if (!isOpenSpace(world.getBlockState(above))) {
                    continue;
                }
                floor.set(x, y, z);
                if (world.getBlockState(floor).isSideSolidFullSquare(world, floor, Direction.UP)) {
                    return Stream.of(above.toImmutable());
                }
            }
        }
        return Stream.empty();
    }

    private static boolean isOpenSpace(BlockState state) {
        return state.isAir() || state.isOf(Blocks.WATER);
    }

    @Override
    public PlacementModifierType<?> getType() {
        return ModWorldgenTypes.CAVE_FLOOR_SEARCH;
    }
}
