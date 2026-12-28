package com.dfheroes.tierstations;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

public class TierStationRecipe {
    public static class IngredientCount {
        public final ResourceLocation item;
        public final int amount;
        public IngredientCount(ResourceLocation item, int amount) {
            this.item = item;
            this.amount = amount;
        }
    }

    private final ResourceLocation output;
    private final List<IngredientCount> ingredients;
    private final int tier;
    private final String source;

    public TierStationRecipe(int tier, String source, ResourceLocation output, List<IngredientCount> ingredients) {
        this.tier = tier;
        this.source = source == null ? output.toString() : source;
        this.output = output;
        this.ingredients = Collections.unmodifiableList(new ArrayList<IngredientCount>(ingredients));
    }

    public int getTier() { return tier; }
    public ResourceLocation getOutputId() { return output; }
    public List<IngredientCount> getIngredients() { return ingredients; }
    public String getSource() { return source; }

    public String getDisplayName() {
        String value = source.replace("im_war_machine", "War Machine")
                .replace("im_mark", "Iron Man Mark")
                .replace("im_", "Iron Man ")
                .replace("tier1_", "").replace("tier2_", "").replace("tier3_", "")
                .replace("tier4_", "").replace("tier5_", "")
                .replace("_", " ");
        String[] words = value.split(" ");
        StringBuilder out = new StringBuilder();
        for (String word : words) {
            if (word.length() == 0) continue;
            if (out.length() > 0) out.append(' ');
            if (word.matches("[0-9]+")) out.append(word);
            else out.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return out.toString();
    }

    public String getSearchText() {
        return (getDisplayName() + " " + source + " " + output.toString()).replace('_', ' ').toLowerCase();
    }

    public ItemStack createOutput() {
        Item item = ForgeRegistries.ITEMS.getValue(output);
        return item == null ? ItemStack.EMPTY : new ItemStack(item, 1);
    }

    public boolean matches(IInventory grid) {
        int requiredTotal = 0;
        for (IngredientCount ingredient : ingredients) requiredTotal += ingredient.amount;
        int inputTotal = 0;
        for (int slot = 0; slot < grid.getSizeInventory(); slot++) {
            ItemStack stack = grid.getStackInSlot(slot);
            if (stack.isEmpty()) continue;
            ResourceLocation id = stack.getItem().getRegistryName();
            if (id == null || getRequiredCount(id) == 0) return false;
            inputTotal += stack.getCount();
        }
        if (inputTotal != requiredTotal) return false;
        for (IngredientCount ingredient : ingredients) {
            int found = 0;
            for (int slot = 0; slot < grid.getSizeInventory(); slot++) {
                ItemStack stack = grid.getStackInSlot(slot);
                if (!stack.isEmpty() && ingredient.item.equals(stack.getItem().getRegistryName())) found += stack.getCount();
            }
            if (found < ingredient.amount) return false;
        }
        return true;
    }

    private int getRequiredCount(ResourceLocation id) {
        int total = 0;
        for (IngredientCount ingredient : ingredients) if (ingredient.item.equals(id)) total += ingredient.amount;
        return total;
    }

    public void consume(IInventory grid) {
        for (IngredientCount ingredient : ingredients) {
            int remaining = ingredient.amount;
            for (int slot = 0; slot < grid.getSizeInventory() && remaining > 0; slot++) {
                ItemStack stack = grid.getStackInSlot(slot);
                if (stack.isEmpty() || !ingredient.item.equals(stack.getItem().getRegistryName())) continue;
                int take = Math.min(remaining, stack.getCount());
                stack.shrink(take);
                remaining -= take;
                if (stack.isEmpty()) grid.setInventorySlotContents(slot, ItemStack.EMPTY);
                else grid.setInventorySlotContents(slot, stack);
            }
        }
    }
}
