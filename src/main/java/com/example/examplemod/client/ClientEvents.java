package com.example.examplemod.client;

import com.example.examplemod.ExampleMod;
import com.example.examplemod.block.EndPortalFrame10x10;
import com.example.examplemod.block.ModBlocks;
import com.example.examplemod.item.ModItems;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

@EventBusSubscriber(modid = ExampleMod.MODID, value = Dist.CLIENT)
public class ClientEvents {

    private static final int[] EYE_COLORS = {
        0xFF0000, 0xCC0000, 0x990000, 0xFF3333, 0xFF6666,
        0xFF8000, 0xCC6600, 0x994C00, 0xFF9933, 0xFFB366,
        0xFFFF00, 0xCCCC00, 0x999900, 0xFFFF33, 0xFFFF66,
        0x00FF00, 0x00CC00, 0x009900, 0x33FF33, 0x66FF66,
        0x00FFFF, 0x00CCCC, 0x009999, 0x33FFFF, 0x66FFFF,
        0x0000FF, 0x0000CC, 0x000099, 0x3333FF, 0x6666FF,
        0x8000FF, 0x6600CC, 0x4C0099, 0x9933FF, 0xB366FF,
        0xFF00FF, 0xCC00CC, 0x990099, 0xFF33FF, 0xFF66FF
    };

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        for (int i = 0; i < 40; i++) {
            final int color = EYE_COLORS[i];
            event.register((stack, tintIndex) -> {
                if (tintIndex == 0) return 0xFF000000 | color;
                return -1;
            }, ModItems.CUSTOM_EYES.get(i).get());
        }
    }

    @SubscribeEvent
    public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register((state, world, pos, tintIndex) -> {
            if (tintIndex == 0) {
                int eyeType = state.getValue(EndPortalFrame10x10.EYE_TYPE);
                if (eyeType > 0 && eyeType <= 40) {
                    return 0xFF000000 | EYE_COLORS[eyeType - 1];
                }
            }
            return -1;
        }, ModBlocks.END_PORTAL_FRAME_10X10.get());
    }
}