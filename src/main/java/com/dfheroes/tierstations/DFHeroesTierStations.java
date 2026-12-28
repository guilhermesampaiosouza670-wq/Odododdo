package com.dfheroes.tierstations;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

@Mod(modid = DFHeroesTierStations.MODID, name = DFHeroesTierStations.NAME, version = DFHeroesTierStations.VERSION,
     dependencies = "required-after:lucraftcore")
public class DFHeroesTierStations {
    public static final String MODID = "dfheroestiers";
    public static final String NAME = "DFHeroes Tier Stations";
    public static final String VERSION = "1.0.0";
    public static final SimpleNetworkWrapper NETWORK = NetworkRegistry.INSTANCE.newSimpleChannel(MODID);

    @Mod.Instance(MODID)
    public static DFHeroesTierStations INSTANCE;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        NetworkRegistry.INSTANCE.registerGuiHandler(this, new TierStationGuiHandler());
        NETWORK.registerMessage(MessageSelectRecipe.Handler.class, MessageSelectRecipe.class, 0, Side.SERVER);
        TierStationRecipes.load();
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        // The five station blocks are registered by ModContent on the Forge event bus.
    }
}
