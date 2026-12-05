package com.example.modobozu.item;

import com.example.modobozu.ModObozu;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(ModObozu.MODID);

    public static final DeferredItem<Item> RAWHIDE =
            ITEMS.registerSimpleItem("rawhide", new Item.Properties());

    public static final DeferredItem<Item> CHARCOAL_WATER =
            ITEMS.register("charcoal_water", CharcoalWaterItem::new);

    public static final DeferredItem<Item> LINER_HELMET =
            ITEMS.registerSimpleItem("liner_helmet", new Item.Properties().stacksTo(1));

    public static final DeferredItem<Item> LINER_CHEST =
            ITEMS.registerSimpleItem("liner_chest", new Item.Properties().stacksTo(1));

    public static final DeferredItem<Item> LINER_LEGS =
            ITEMS.registerSimpleItem("liner_legs", new Item.Properties().stacksTo(1));

    public static final DeferredItem<Item> LINER_BOOTS =
            ITEMS.registerSimpleItem("liner_boots", new Item.Properties().stacksTo(1));
    // Intermediate Materials
    public static final DeferredItem<Item> HEATING_GOO =
            ITEMS.registerSimpleItem("heating_goo", new Item.Properties());

    public static final DeferredItem<Item> COOLING_GOO =
            ITEMS.registerSimpleItem("cooling_goo", new Item.Properties());

    public static final DeferredItem<Item> WARMING_LINER_MATERIAL =
            ITEMS.registerSimpleItem("warming_liner_material", new Item.Properties());

    public static final DeferredItem<Item> COOLING_LINER_MATERIAL =
            ITEMS.registerSimpleItem("cooling_liner_material", new Item.Properties());

    public static final DeferredItem<Item> THERMAL_REGULATING_MATERIAL =
            ITEMS.registerSimpleItem("thermal_regulating_material", new Item.Properties());

}