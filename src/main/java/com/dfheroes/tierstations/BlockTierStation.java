package com.dfheroes.tierstations;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.creativetab.CreativeTabs;

public class BlockTierStation extends Block {
    private final int tier;

    public BlockTierStation(int tier) {
        super(Material.IRON);
        this.tier = tier;
        String name = "tier" + tier + "_fabricator";
        setRegistryName(new ResourceLocation(DFHeroesTierStations.MODID, name));
        setUnlocalizedName(DFHeroesTierStations.MODID + "." + name);
        setCreativeTab(CreativeTabs.MISC);
        setHardness(3.5F + (tier * 0.6F));
        setResistance(8.0F + (tier * 2.0F));
        setSoundType(SoundType.METAL);
        setHarvestLevel("pickaxe", Math.min(3, Math.max(1, tier - 1)));
    }

    public int getTier() { return tier; }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state,
            EntityPlayer player, EnumHand hand, EnumFacing facing,
            float hitX, float hitY, float hitZ) {
        if (!world.isRemote) {
            player.openGui(DFHeroesTierStations.INSTANCE, tier - 1, world,
                    pos.getX(), pos.getY(), pos.getZ());
        }
        return true;
    }
}
