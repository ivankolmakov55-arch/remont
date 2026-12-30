package com.example.remont;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/** Строительный мусор: правый клик по баку выбрасывает всю стопку. */
public class DebrisItem extends Item {
    public DebrisItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (!level.getBlockState(context.getClickedPos()).is(Remont.TRASH_BIN)) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            context.getItemInHand().setCount(0);
            level.levelEvent(2001, context.getClickedPos(),
                    net.minecraft.world.level.block.Block.getId(level.getBlockState(context.getClickedPos())));
        }
        return InteractionResult.SUCCESS;
    }
}
