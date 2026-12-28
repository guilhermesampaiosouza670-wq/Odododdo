package com.dfheroes.tierstations;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;

public class GuiTierStation extends GuiContainer {
    private final int tier;
    private final ContainerTierStation station;
    private GuiTextField searchField;
    private int page = 0;
    private final int rowsPerPage = 6;
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[] {
        new ResourceLocation(DFHeroesTierStations.MODID, "textures/gui/tier1_fabricator.png"),
        new ResourceLocation(DFHeroesTierStations.MODID, "textures/gui/tier2_fabricator.png"),
        new ResourceLocation(DFHeroesTierStations.MODID, "textures/gui/tier3_fabricator.png"),
        new ResourceLocation(DFHeroesTierStations.MODID, "textures/gui/tier4_fabricator.png"),
        new ResourceLocation(DFHeroesTierStations.MODID, "textures/gui/tier5_fabricator.png")
    };

    public GuiTierStation(ContainerTierStation container, int tier) {
        super(container);
        this.station = container;
        this.tier = tier;
        this.xSize = 320;
        this.ySize = 214;
    }

    @Override
    public void initGui() {
        super.initGui();
        searchField = new GuiTextField(0, fontRenderer, guiLeft + 8, guiTop + 26, 122, 13);
        searchField.setMaxStringLength(40);
        refreshRecipeButtons();
    }

    private List<Integer> getFilteredIndices() {
        List<Integer> result = new ArrayList<Integer>();
        String query = searchField == null ? "" : searchField.getText().toLowerCase();
        List<TierStationRecipe> recipes = TierStationRecipes.getRecipes(tier);
        for (int i = 0; i < recipes.size(); i++) {
            if (query.length() == 0 || recipes.get(i).getSearchText().contains(query)) result.add(i);
        }
        return result;
    }

    private void refreshRecipeButtons() {
        for (int i = buttonList.size() - 1; i >= 0; i--) {
            int id = buttonList.get(i).id;
            if (id == 1 || id == 2 || (id >= 10 && id < 10 + rowsPerPage)) buttonList.remove(i);
        }
        List<Integer> filtered = getFilteredIndices();
        int pageCount = Math.max(1, (filtered.size() + rowsPerPage - 1) / rowsPerPage);
        if (page >= pageCount) page = pageCount - 1;
        buttonList.add(new GuiButton(1, guiLeft + 8, guiTop + 145, 54, 14, "< ANTERIOR"));
        buttonList.add(new GuiButton(2, guiLeft + 76, guiTop + 163, 54, 14, "PRÓXIMA >"));
        for (int row = 0; row < rowsPerPage; row++) {
            int filteredIndex = page * rowsPerPage + row;
            String label = "-";
            if (filteredIndex < filtered.size()) {
                TierStationRecipe recipe = TierStationRecipes.getRecipe(tier, filtered.get(filteredIndex));
                label = recipe == null ? "-" : recipe.getDisplayName();
                if (label.length() > 18) label = label.substring(0, 17) + "…";
            }
            GuiButton button = new GuiButton(10 + row, guiLeft + 8, guiTop + 44 + row * 15, 122, 14, label);
            button.enabled = filteredIndex < filtered.size();
            buttonList.add(button);
        }
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 1) {
            page = Math.max(0, page - 1);
            refreshRecipeButtons();
            return;
        }
        if (button.id == 2) {
            page++;
            refreshRecipeButtons();
            return;
        }
        if (button.id >= 10 && button.id < 10 + rowsPerPage) {
            int row = button.id - 10;
            List<Integer> filtered = getFilteredIndices();
            int index = page * rowsPerPage + row;
            if (index < filtered.size()) {
                int selected = filtered.get(index);
                station.selectRecipe(selected);
                DFHeroesTierStations.NETWORK.sendToServer(new MessageSelectRecipe(tier, selected));
            }
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (searchField != null && searchField.textboxKeyTyped(typedChar, keyCode)) {
            page = 0;
            refreshRecipeButtons();
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        if (searchField != null) searchField.mouseClicked(mouseX, mouseY, mouseButton);
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        if (searchField != null) searchField.drawTextBox();
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        mc.getTextureManager().bindTexture(TEXTURES[tier - 1]);
        drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        fontRenderer.drawString("FABRICADOR - TIER " + roman(tier), 8, 7, 0xFFFFFF);
        fontRenderer.drawString("CATÁLOGO", 8, 17, 0xC9D4E0);
        fontRenderer.drawString("COMPONENTES", 146, 25, 0xC9D4E0);
        fontRenderer.drawString("SAÍDA", 260, 59, 0xC9D4E0);
        List<Integer> filtered = getFilteredIndices();
        int pages = Math.max(1, (filtered.size() + rowsPerPage - 1) / rowsPerPage);
        fontRenderer.drawString((page + 1) + "/" + pages, 8, 181, 0xFFFFFF);
        TierStationRecipe selected = TierStationRecipes.getRecipe(tier, station.getSelectedRecipeIndex());
        if (selected != null) {
            String name = selected.getDisplayName();
            if (name.length() > 26) name = name.substring(0, 25) + "…";
            fontRenderer.drawString(name, 146, 120, 0xFFFFFF);
        }
    }

    private static String roman(int tier) {
        switch (tier) {
            case 1: return "I";
            case 2: return "II";
            case 3: return "III";
            case 4: return "IV";
            default: return "V";
        }
    }
}
