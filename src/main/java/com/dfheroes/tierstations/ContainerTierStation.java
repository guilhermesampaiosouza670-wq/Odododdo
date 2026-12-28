package com.dfheroes.tierstations;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.inventory.InventoryCraftResult;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class ContainerTierStation extends Container {
    private final InventoryCrafting craftMatrix;
    private final InventoryCraftResult craftResult;
    private final int tier;
    private final World world;
    private final BlockPos pos;
    private int selectedRecipeIndex = 0;

    public ContainerTierStation(InventoryPlayer playerInventory, EntityPlayer player, int tier, World world, BlockPos pos) {
        this.tier = tier;
        this.world = world;
        this.pos = pos;
        this.craftMatrix = new InventoryCrafting(this, 4, 4);
        this.craftResult = new InventoryCraftResult();

        // 4x4 ingredient grid supports the largest existing DFHeroes recipe (13 distinct materials).
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 4; col++) {
                addSlotToContainer(new Slot(craftMatrix, col + row * 4, 146 + col * 18, 44 + row * 18));
            }
        }

        // Output shows the currently selected armor piece; duplicate material costs remain selectable.
        addSlotToContainer(new Slot(craftResult, 0, 263, 76) {
            @Override public boolean isItemValid(ItemStack stack) { return false; }
            @Override public ItemStack onTake(EntityPlayer playerIn, ItemStack stack) {
                TierStationRecipe recipe = TierStationRecipes.findMatching(tier, selectedRecipeIndex, craftMatrix);
                if (recipe != null) recipe.consume(craftMatrix);
                ContainerTierStation.this.onCraftMatrixChanged(craftMatrix);
                return stack;
            }
        });

        // Player inventory, centered beneath the machine area.
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlotToContainer(new Slot(playerInventory, col + row * 9 + 9, 146 + col * 18, 143 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlotToContainer(new Slot(playerInventory, col, 146 + col * 18, 197));
        }
        onCraftMatrixChanged(craftMatrix);
    }

    public int getTier() { return tier; }
    public int getSelectedRecipeIndex() { return selectedRecipeIndex; }

    public void selectRecipe(int index) {
        int count = TierStationRecipes.getRecipeCount(tier);
        if (count == 0) selectedRecipeIndex = 0;
        else selectedRecipeIndex = Math.max(0, Math.min(index, count - 1));
        onCraftMatrixChanged(craftMatrix);
        detectAndSendChanges();
    }

    @Override
    public void onCraftMatrixChanged(IInventory inventoryIn) {
        super.onCraftMatrixChanged(inventoryIn);
        TierStationRecipe recipe = TierStationRecipes.findMatching(tier, selectedRecipeIndex, craftMatrix);
        craftResult.setInventorySlotContents(0, recipe == null ? ItemStack.EMPTY : recipe.createOutput());
    }

    @Override
    public boolean canInteractWith(EntityPlayer playerIn) {
        return world.isRemote || (world.getBlockState(pos).getBlock() == ModContent.STATIONS[tier - 1]
                && playerIn.getDistanceSqToCenter(pos) < 64.0D);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer playerIn, int index) {
        // Deliberately disable shift-clicking so ingredients cannot be consumed unexpectedly.
        return ItemStack.EMPTY;
    }

    @Override
    public void onContainerClosed(EntityPlayer playerIn) {
        super.onContainerClosed(playerIn);
        if (!world.isRemote) {
            for (int slot = 0; slot < craftMatrix.getSizeInventory(); slot++) {
                ItemStack stack = craftMatrix.removeStackFromSlot(slot);
                if (!stack.isEmpty() && !playerIn.inventory.addItemStackToInventory(stack)) {
                    playerIn.dropItem(stack, false);
                }
            }
        }
    }
}
