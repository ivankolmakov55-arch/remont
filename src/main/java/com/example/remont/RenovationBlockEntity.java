package com.example.remont;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Помнит, какой блок был до ремонта. */
public class RenovationBlockEntity extends BlockEntity {
    private BlockState base = Blocks.STONE.defaultBlockState();

    public RenovationBlockEntity(BlockPos pos, BlockState state) {
        super(Remont.RENOVATION_ENTITY, pos, state);
    }

    public BlockState getBase() {
        return base;
    }

    public void setBase(BlockState base) {
        this.base = base;
        setChanged();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("base", BlockState.CODEC, base);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        base = input.read("base", BlockState.CODEC).orElse(Blocks.STONE.defaultBlockState());
    }
}
