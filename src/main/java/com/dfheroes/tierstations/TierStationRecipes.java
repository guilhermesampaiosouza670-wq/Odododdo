package com.dfheroes.tierstations;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.inventory.IInventory;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.FMLLog;

public final class TierStationRecipes {
    private static final List<TierStationRecipe>[] RECIPES = new List[5];
    private static boolean loaded = false;

    private TierStationRecipes() {}

    public static synchronized void load() {
        if (loaded) return;
        for (int tier = 1; tier <= 5; tier++) {
            List<TierStationRecipe> list = new ArrayList<TierStationRecipe>();
            String path = "assets/dfheroestiers/benchrecipes/tier" + tier + ".json";
            try (InputStream stream = TierStationRecipes.class.getClassLoader().getResourceAsStream(path)) {
                if (stream == null) throw new IllegalStateException("Missing resource: " + path);
                JsonObject root = new JsonParser().parse(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
                JsonArray recipes = root.getAsJsonArray("recipes");
                for (JsonElement element : recipes) {
                    JsonObject recipe = element.getAsJsonObject();
                    String source = recipe.has("source") ? recipe.get("source").getAsString() : "";
                    ResourceLocation output = new ResourceLocation(recipe.get("output").getAsString());
                    List<TierStationRecipe.IngredientCount> ingredients = new ArrayList<TierStationRecipe.IngredientCount>();
                    JsonArray values = recipe.getAsJsonArray("ingredients");
                    for (JsonElement value : values) {
                        JsonObject ingredient = value.getAsJsonObject();
                        ingredients.add(new TierStationRecipe.IngredientCount(
                                new ResourceLocation(ingredient.get("item").getAsString()),
                                ingredient.get("amount").getAsInt()));
                    }
                    if (!ingredients.isEmpty()) list.add(new TierStationRecipe(tier, source, output, ingredients));
                }
                RECIPES[tier - 1] = Collections.unmodifiableList(list);
                FMLLog.info("[DFHeroes Tier Stations] Loaded %d recipes for Tier %d", list.size(), tier);
            } catch (Exception e) {
                RECIPES[tier - 1] = Collections.emptyList();
                FMLLog.warning("[DFHeroes Tier Stations] Could not load %s: %s", path, e.toString());
            }
        }
        loaded = true;
    }

    public static List<TierStationRecipe> getRecipes(int tier) {
        if (!loaded) load();
        if (tier < 1 || tier > 5 || RECIPES[tier - 1] == null) return Collections.emptyList();
        return RECIPES[tier - 1];
    }

    public static TierStationRecipe getRecipe(int tier, int index) {
        List<TierStationRecipe> list = getRecipes(tier);
        return index >= 0 && index < list.size() ? list.get(index) : null;
    }

    public static TierStationRecipe findMatching(int tier, int index, IInventory grid) {
        TierStationRecipe recipe = getRecipe(tier, index);
        return recipe != null && !recipe.createOutput().isEmpty() && recipe.matches(grid) ? recipe : null;
    }

    public static int getRecipeCount(int tier) { return getRecipes(tier).size(); }
}
