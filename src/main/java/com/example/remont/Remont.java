package com.example.remont;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class Remont implements ModInitializer {
    public static final String ID = "remont";
    private static final List<Item> TAB_ITEMS = new ArrayList<>();

    public static final TagKey<Block> PLASTERABLE = TagKey.create(Registries.BLOCK, id("plasterable"));

    public static final Block WALL = block("wall", RenovationBlock::new,
            BlockBehaviour.Properties.of().strength(1.5F, 6.0F));
    public static final BlockEntityType<RenovationBlockEntity> RENOVATION_ENTITY = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE, id("wall"),
            FabricBlockEntityTypeBuilder.create(RenovationBlockEntity::new, WALL).build());

    public static final Block TRASH_BIN = blockWithItem("trash_bin", TrashBinBlock::new,
            BlockBehaviour.Properties.of().strength(1.0F).noOcclusion());
    public static final Block PVC_WINDOW = blockWithItem("pvc_window", PvcWindowBlock::new,
            BlockBehaviour.Properties.of().strength(0.8F).noOcclusion());
    public static final Block PVC_DOOR = blockWithItem("pvc_door", HouseDoorBlock::new,
            BlockBehaviour.Properties.of().strength(1.5F).noOcclusion());
    public static final Block INTERIOR_DOOR = blockWithItem("interior_door", HouseDoorBlock::new,
            BlockBehaviour.Properties.of().strength(2.0F).noOcclusion());
    public static final Block METAL_DOOR = blockWithItem("metal_door", HouseDoorBlock::new,
            BlockBehaviour.Properties.of().strength(4.0F, 8.0F).noOcclusion());

    public static final Item WALL_CHASER = item("wall_chaser",
            p -> new RenovationItem(p, RenovationItem.Kind.CHASER, null), new Item.Properties().durability(256));
    public static final Item CHIPPING_HAMMER = item("chipping_hammer",
            p -> new RenovationItem(p, RenovationItem.Kind.CHIPPER, null), new Item.Properties().durability(256));
    public static final Item HAMMER_DRILL = item("hammer_drill", Item::new, new Item.Properties().stacksTo(1));
    public static final Item PLASTER = item("plaster",
            p -> new RenovationItem(p, RenovationItem.Kind.PLASTER, null), new Item.Properties());
    public static final Item CABLE = item("cable",
            p -> new RenovationItem(p, RenovationItem.Kind.CABLE, null), new Item.Properties());
    public static final Item DEBRIS = item("debris", DebrisItem::new, new Item.Properties());

    static {
        for (Finish color : Finish.values()) {
            if (color.isPaint()) {
                item("paint_" + color.getSerializedName(),
                        p -> new RenovationItem(p, RenovationItem.Kind.PAINT, color),
                        new Item.Properties().durability(64));
            }
        }
    }

    private static Identifier id(String name) {
        return Identifier.fromNamespaceAndPath(ID, name);
    }

    private static Block block(String name, Function<BlockBehaviour.Properties, Block> factory,
                               BlockBehaviour.Properties properties) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, id(name));
        return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.setId(key)));
    }

    private static Block blockWithItem(String name, Function<BlockBehaviour.Properties, Block> factory,
                                       BlockBehaviour.Properties properties) {
        Block block = block(name, factory, properties);
        item(name, p -> new BlockItem(block, p), new Item.Properties().useBlockDescriptionPrefix());
        return block;
    }

    private static Item item(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id(name));
        Item item = Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
        TAB_ITEMS.add(item);
        return item;
    }

    @Override
    public void onInitialize() {
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id("tab"), FabricCreativeModeTab.builder()
                .title(Component.translatable("itemGroup.remont"))
                .icon(() -> new ItemStack(WALL_CHASER))
                .displayItems((context, output) -> TAB_ITEMS.forEach(output::accept))
                .build());
    }
}
