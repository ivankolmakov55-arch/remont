package com.example.remont;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

/** Отремонтированная стена: штроба, кабель, штукатурка или краска. */
public class RenovationBlock extends Block implements EntityBlock {
    public static final EnumProperty<Finish> FINISH = EnumProperty.create("finish", Finish.class);
    public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;
    public static final BooleanProperty HORIZONTAL = BooleanProperty.create("horizontal");
    public static final BooleanProperty GROOVE = BooleanProperty.create("groove");
    public static final BooleanProperty CABLE = BooleanProperty.create("cable");
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    private static final int MAX_CABLE = 512;

    public RenovationBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(FINISH, Finish.PLASTER)
                .setValue(FACING, Direction.NORTH)
                .setValue(HORIZONTAL, false)
                .setValue(GROOVE, false)
                .setValue(CABLE, false)
                .setValue(POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FINISH, FACING, HORIZONTAL, GROOVE, CABLE, POWERED);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RenovationBlockEntity(pos, state);
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        List<ItemStack> drops = new ArrayList<>();
        if (params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof RenovationBlockEntity wall) {
            drops.add(new ItemStack(wall.getBase().getBlock()));
        }
        if (state.getValue(FINISH).isCoated()) drops.add(new ItemStack(Remont.DEBRIS));
        if (state.getValue(CABLE)) drops.add(new ItemStack(Remont.CABLE));
        return drops;
    }

    // ---------- Кабель работает как редстоун ----------

    @Override
    protected boolean isSignalSource(BlockState state) {
        return state.getValue(CABLE);
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(CABLE) && state.getValue(POWERED) ? 15 : 0;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        boolean newCable = state.getValue(CABLE) && (!oldState.is(this) || !oldState.getValue(CABLE));
        if (newCable && !level.isClientSide()) updateNetwork(level, pos);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block,
                                   Orientation orientation, boolean movedByPiston) {
        if (state.getValue(CABLE) && !level.isClientSide()) updateNetwork(level, pos);
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        if (state.getValue(CABLE)) level.updateNeighborsAt(pos, this);
    }

    /** Обходит всю связанную проводку и включает или выключает её целиком. */
    private void updateNetwork(Level level, BlockPos start) {
        Set<BlockPos> network = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        network.add(start);
        queue.add(start);
        boolean powered = false;

        while (!queue.isEmpty()) {
            BlockPos pos = queue.poll();
            for (Direction dir : Direction.values()) {
                BlockPos next = pos.relative(dir);
                BlockState other = level.getBlockState(next);
                if (other.is(this)) {
                    if (other.getValue(CABLE) && network.size() < MAX_CABLE && network.add(next)) queue.add(next);
                } else if (!other.is(Blocks.REDSTONE_WIRE) && other.isSignalSource()
                        && level.getSignal(next, dir) > 0) {
                    // Редстоуновую пыль как вход не берём, иначе сеть "залипает" включённой
                    powered = true;
                }
            }
        }

        List<BlockPos> changed = new ArrayList<>();
        for (BlockPos pos : network) {
            BlockState state = level.getBlockState(pos);
            if (state.is(this) && state.getValue(POWERED) != powered) {
                level.setBlock(pos, state.setValue(POWERED, powered), Block.UPDATE_CLIENTS);
                changed.add(pos);
            }
        }
        for (BlockPos pos : changed) level.updateNeighborsAt(pos, this);
    }
}
