package mod.codewarrior.treestumps.mixin;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.PillarBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;


@Mixin(AbstractBlock.AbstractBlockState.class)
public abstract class TreestumpsMixin {
    @Shadow
    protected abstract BlockState asBlockState();

    @Inject(at = @At("RETURN"), method = "calcBlockBreakingDelta", cancellable = true)
    public void onCalcBlockBreakingDelta(PlayerEntity player, BlockView world, BlockPos pos, CallbackInfoReturnable<Float> info) {
        BlockState state = this.asBlockState();
        if (isLog(state) && isDirt(world.getBlockState(pos.down()))) {
            info.setReturnValue(info.getReturnValue() * 0.05f);
        } else if (isDirt(state) && isLog(world.getBlockState(pos.up()))) {
            info.setReturnValue(info.getReturnValue() * 0.01f);
        }
    }

    @Unique
    public boolean isLog(BlockState state) {
        if (state.getBlock() instanceof PillarBlock) {
            if (state.getProperties().contains(PillarBlock.AXIS)) {
                return state.get(PillarBlock.AXIS).equals(Direction.Axis.Y) && state.isIn(BlockTags.LOGS);
            }
        }

        return state.isIn(BlockTags.LOGS);
    }

    @Unique
    public boolean isDirt(BlockState state) {
        return state.isIn(BlockTags.DIRT);
    }
}
