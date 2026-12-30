package com.example.remont;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;

/** Все ремонтные инструменты и материалы. */
public class RenovationItem extends Item {
    public enum Kind { CHASER, CHIPPER, PLASTER, PAINT, CABLE }

    private final Kind kind;
    private final Finish color; // только для краски

    public RenovationItem(Properties properties, Kind kind, Finish color) {
        super(properties);
        this.kind = kind;
        this.color = color;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        Player player = context.getPlayer();
        boolean ours = state.is(Remont.WALL);
        Finish finish = ours ? state.getValue(RenovationBlock.FINISH) : null;
        BlockState result = null;
        boolean restore = false;
        boolean debris = false;

        switch (kind) {
            case CHASER -> {
                Direction face = context.getClickedFace();
                boolean horizontal = player != null && player.isShiftKeyDown();
                boolean allowed = ours
                        ? finish.isCoated() && !state.getValue(RenovationBlock.GROOVE)
                        : isWall(level, pos, state) && state.is(Remont.PLASTERABLE);
                if (allowed) {
                    result = (ours ? state : Remont.WALL.defaultBlockState())
                            .setValue(RenovationBlock.FINISH, Finish.CUT)
                            .setValue(RenovationBlock.FACING, face)
                            .setValue(RenovationBlock.HORIZONTAL, horizontal);
                }
            }
            case CHIPPER -> {
                if (!ours || finish == Finish.CHASED) break;
                if (finish == Finish.CUT) {
                    result = state.setValue(RenovationBlock.FINISH, Finish.CHASED)
                            .setValue(RenovationBlock.GROOVE, true);
                } else if (state.getValue(RenovationBlock.GROOVE)) {
                    result = state.setValue(RenovationBlock.FINISH, Finish.CHASED);
                } else if (level.getBlockEntity(pos) instanceof RenovationBlockEntity wall) {
                    result = wall.getBase();
                    restore = true;
                }
                debris = result != null;
            }
            case PLASTER -> {
                if (ours) {
                    if (finish == Finish.CHASED || finish.isPaint()) {
                        result = state.setValue(RenovationBlock.FINISH, Finish.PLASTER);
                    }
                } else if (isWall(level, pos, state) && state.is(Remont.PLASTERABLE)) {
                    result = Remont.WALL.defaultBlockState();
                }
            }
            case PAINT -> {
                if (ours) {
                    if (finish.isCoated() && finish != color) result = state.setValue(RenovationBlock.FINISH, color);
                } else if (isWall(level, pos, state)) {
                    result = Remont.WALL.defaultBlockState().setValue(RenovationBlock.FINISH, color);
                }
            }
            case CABLE -> {
                if (ours && finish == Finish.CHASED && !state.getValue(RenovationBlock.CABLE)) {
                    result = state.setValue(RenovationBlock.CABLE, true);
                }
            }
        }

        if (result == null) return InteractionResult.PASS;
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        level.setBlock(pos, result, Block.UPDATE_ALL);
        if (!ours && !restore && level.getBlockEntity(pos) instanceof RenovationBlockEntity wall) {
            wall.setBase(state);
        }
        level.levelEvent(2001, pos, Block.getId(state)); // частицы и звук
        if (debris) {
            Block.popResource(level, pos.relative(context.getClickedFace()), Remont.DEBRIS.getDefaultInstance());
        }

        if (player != null && !player.getAbilities().instabuild) {
            if (kind == Kind.PLASTER || kind == Kind.CABLE) {
                context.getItemInHand().shrink(1);
            } else {
                context.getItemInHand().hurtAndBreak(1, player, context.getHand());
            }
        }
        return InteractionResult.SUCCESS;
    }

    /** Обычный полный блок без содержимого и не бедрок. */
    private static boolean isWall(Level level, BlockPos pos, BlockState state) {
        return state.getRenderShape() == RenderShape.MODEL
                && !state.hasBlockEntity()
                && state.getDestroySpeed(level, pos) >= 0
                && state.isCollisionShapeFullBlock(level, pos);
    }
}
