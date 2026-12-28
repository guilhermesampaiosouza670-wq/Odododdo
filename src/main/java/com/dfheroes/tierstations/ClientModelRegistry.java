package com.dfheroes.tierstations;

import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid = DFHeroesTierStations.MODID, value = Side.CLIENT)
public final class ClientModelRegistry {
    private ClientModelRegistry() {}

    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        for (int tier = 1; tier <= 5; tier++) {
            Item item = Item.getItemFromBlock(ModContent.STATIONS[tier - 1]);
            ModelLoader.setCustomModelResourceLocation(item, 0,
                    new ModelResourceLocation(DFHeroesTierStations.MODID + ":tier" + tier + "_fabricator", "inventory"));
        }
    }
}
