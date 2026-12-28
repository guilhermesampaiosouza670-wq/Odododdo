package com.dfheroes.tierstations;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.network.IGuiHandler;

public class TierStationGuiHandler implements IGuiHandler {
    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        int tier = id + 1;
        if (tier < 1 || tier > 5) return null;
        BlockPos pos = new BlockPos(x, y, z);
        if (world.getBlockState(pos).getBlock() != ModContent.STATIONS[tier - 1]) return null;
        return new ContainerTierStation(player.inventory, player, tier, world, pos);
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        int tier = id + 1;
        if (tier < 1 || tier > 5) return null;
        BlockPos pos = new BlockPos(x, y, z);
        ContainerTierStation container = new ContainerTierStation(player.inventory, player, tier, world, pos);
        return new GuiTierStation(container, tier);
    }
}
