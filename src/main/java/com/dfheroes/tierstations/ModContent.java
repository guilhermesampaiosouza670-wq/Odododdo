package com.dfheroes.tierstations;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = DFHeroesTierStations.MODID)
public final class ModContent {
    public static final BlockTierStation[] STATIONS = new BlockTierStation[5];

    static {
        for (int tier = 1; tier <= 5; tier++) {
            STATIONS[tier - 1] = new BlockTierStation(tier);
        }
    }

    private ModContent() {}

    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> event) {
        for (BlockTierStation block : STATIONS) event.getRegistry().register(block);
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        for (BlockTierStation block : STATIONS) {
            ItemBlock item = new ItemBlock(block);
            item.setRegistryName(block.getRegistryName());
            item.setTranslationKey(DFHeroesTierStations.MODID + ".tier" + block.getTier() + "_fabricator");
            event.getRegistry().register(item);
        }
    }
}
