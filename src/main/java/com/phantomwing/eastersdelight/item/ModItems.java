package com.phantomwing.eastersdelight.item;

import com.google.common.collect.Sets;
import com.phantomwing.eastersdelight.EastersDelight;
import com.phantomwing.eastersdelight.block.ModBlocks;
import com.phantomwing.eastersdelight.item.custom.DyedEggItem;
import com.phantomwing.eastersdelight.item.custom.EggPatternItem;
import com.phantomwing.eastersdelight.food.FoodValues;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

import java.util.LinkedHashSet;

public class ModItems {
    public static final int EGG_STACK_SIZE = 16;
    public static final int BOWL_STACK_SIZE = 16;
    public static final int BOTTLE_STACK_SIZE = 16;

    public static LinkedHashSet<Item> CREATIVE_TAB_ITEMS = Sets.newLinkedHashSet();

    // Blocks
    public static final Item EGG_PAINTER = registerBlockWithTab(ModBlocks.EGG_PAINTER);

    // Eggs
    public static final Item BOILED_EGG = registerWithTab("boiled_egg", new ItemNameBlockItem(
            ModBlocks.BOILED_EGG, baseItem().food(FoodValues.BOILED_EGG)));
    public static final Item EGG_SLICE = registerWithTab("egg_slice", new Item(
            baseItem().food(FoodValues.EGG_SLICE)));

    // Food
    public static final Item CHOCOLATE_EGG = registerWithTab("chocolate_egg", new Item(
            baseItem().food(FoodValues.CHOCOLATE_EGG)));
    public static final Item BUNNY_COOKIE = registerWithTab("bunny_cookie", new Item(
            baseItem().food(vectorwing.farmersdelight.common.FoodValues.COOKIES)));

    // Patterns
    public static final Item EGG_PATTERN = registerWithTab("egg_pattern", new EggPatternItem(
            baseItem()));

    // Dyed eggs
    public static final Item DYED_EGG = registerDyedEggWithTab(ModBlocks.DYED_EGG);

    // Helper functions
    public static Item.Properties baseItem() {
        return new Item.Properties();
    }

    public static Item.Properties bottleItem() {
        return baseItem().craftRemainder(Items.GLASS_BOTTLE).stacksTo(BOTTLE_STACK_SIZE);
    }

    public static Item.Properties bowlItem() {
        return baseItem().craftRemainder(Items.BOWL).stacksTo(BOWL_STACK_SIZE);
    }

    public static Item.Properties feastItem() {
        return baseItem().craftRemainder(Items.BOWL).stacksTo(1);
    }

    // Registry functions
    private static Item registerWithTab(String name, Item item) {
        Item registeredItem = Registry.register(BuiltInRegistries.ITEM, ResourceLocation.fromNamespaceAndPath(EastersDelight.MOD_ID, name), item);

        CREATIVE_TAB_ITEMS.add(registeredItem);

        return registeredItem;
    }

    private static Item registerBlockWithTab(Block block) {
        return registerBlockWithTab(block, baseItem());
    }

    private static Item registerBlockWithTab(Block block, Item.Properties settings) {
        String name = BuiltInRegistries.BLOCK.getKey(block).getPath();
        Item item = Registry.register(BuiltInRegistries.ITEM, ResourceLocation.fromNamespaceAndPath(EastersDelight.MOD_ID, name),
                new BlockItem(block, settings));

        CREATIVE_TAB_ITEMS.add(item);

        return item;
    }

    private static Item registerDyedEggWithTab(Block block) {
        String name = BuiltInRegistries.BLOCK.getKey(block).getPath();
        Item item = Registry.register(BuiltInRegistries.ITEM,
                ResourceLocation.fromNamespaceAndPath(EastersDelight.MOD_ID, name),
                new DyedEggItem(block, baseItem().food(FoodValues.BOILED_EGG)));

        CREATIVE_TAB_ITEMS.add(item);

        return item;
    }

    public static void register() {
        EastersDelight.LOGGER.info("Registering items for " + EastersDelight.MOD_ID);
    }
}
