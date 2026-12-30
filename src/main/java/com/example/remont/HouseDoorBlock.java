package com.example.remont;

import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.storage.loot.LootParams;

public class HouseDoorBlock extends DoorBlock {
    public HouseDoorBlock(Properties properties) {
        super(BlockSetType.DEFAULT_WOOD, properties); // открывается рукой и редстоуном
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER ? List.of(new ItemStack(this)) : List.of();
    }
}
