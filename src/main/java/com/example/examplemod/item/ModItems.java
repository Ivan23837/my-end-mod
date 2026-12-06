package com.example.examplemod.item;

import com.example.examplemod.ExampleMod;
import net.minecraft.world.item.EnderEyeItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ExampleMod.MODID);
    public static final List<DeferredItem<Item>> CUSTOM_EYES = new ArrayList<>();

    static {
        for (int i = 0; i < 40; i++) {
            String name = "eye_" + i;
            // Используем EnderEyeItem вместо обычного Item
            DeferredItem<Item> eye = ITEMS.register(name, () -> new EnderEyeItem(new Item.Properties()));
            CUSTOM_EYES.add(eye);
        }
    }
}