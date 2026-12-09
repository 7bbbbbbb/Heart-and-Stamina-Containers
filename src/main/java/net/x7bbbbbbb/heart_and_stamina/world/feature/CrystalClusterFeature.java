package net.x7bbbbbbb.heart_and_stamina.world.feature;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.SimpleBlockFeatureConfig;
import net.minecraft.world.gen.feature.util.FeatureContext;

public class CrystalClusterFeature extends Feature<SimpleBlockFeatureConfig> {
    public CrystalClusterFeature() {
        super(SimpleBlockFeatureConfig.CODEC);
    }

    @Override
    public boolean generate(FeatureContext<SimpleBlockFeatureConfig> context) {
        StructureWorldAccess world = context.getWorld();
        BlockPos pos = context.getOrigin();
        BlockState state = context.getConfig().toPlace().get(context.getRandom(), pos);

        if (state.contains(Properties.WATERLOGGED)) {
            state = state.with(Properties.WATERLOGGED, world.getFluidState(pos).isIn(FluidTags.WATER));
        }
        if (!state.canPlaceAt(world, pos)) {
            return false;
        }
        world.setBlockState(pos, state, Block.NOTIFY_LISTENERS);
        return true;
    }
}
