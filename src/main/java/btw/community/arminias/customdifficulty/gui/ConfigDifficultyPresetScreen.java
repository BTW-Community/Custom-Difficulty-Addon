package btw.community.arminias.customdifficulty.gui;

import btw.community.arminias.customdifficulty.CustomDifficultyAddon;
import btw.community.arminias.customdifficulty.DifficultyGenerator;
import btw.world.util.difficulty.Difficulties;
import btw.world.util.difficulty.Difficulty;
import btw.world.util.difficulty.DifficultyParam;
import emi.dev.emi.emi.EmiPort;
import emi.dev.emi.emi.api.widget.TextWidget;
import emi.dev.emi.emi.screen.ConfigPresetScreen;
import emi.dev.emi.emi.screen.widget.config.ListWidget;
import emi.shims.java.net.minecraft.client.gui.Element;
import emi.shims.java.net.minecraft.text.TextImpl;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;

public class ConfigDifficultyPresetScreen extends ConfigPresetScreen {
    private HashMap<String, Object> properties;
    private Field listField;

    {
        try {
            listField = ConfigPresetScreen.class.getDeclaredField("list");
            listField.setAccessible(true);
        } catch (NoSuchFieldException e) {
            throw new RuntimeException(e);
        }
    }

    public ConfigDifficultyPresetScreen(GuiCustomDifficulty gui) {
        super(gui);
        this.properties = gui.properties;
    }

    @Override
    public void init() {
        this.addDrawable(new TextWidget(new TextImpl(() -> "Custom Difficulty Config", ""), this.width / 2 - 55, 16, 0xffffff, false));
        int w = Math.min(400, this.width - 40);
        int x = (this.width - w) / 2;
        this.addDrawableChild(EmiPort.newButton(x + w / 2 + 2, this.height - 30, w / 2 - 2, 20, EmiPort.translatable("gui.done"), button -> this.close()));
        try {
            this.listField.set(this, new ListWidget(this.client, this.width, this.height, 40, this.height - 40));
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
        try {
            for (Difficulty difficulty : Difficulties.DIFFICULTY_LIST) {
                if (difficulty == null || difficulty == CustomDifficultyAddon.getInstance().getCustomDifficulty() || difficulty.getParamValue(DifficultyParam.IsRestricted.class)) continue;
                TextImpl translation = new TextImpl(difficulty::getLocalizedName, "");
                ((ListWidget) this.listField.get(this)).addEntry(new PresetWidget(() -> {
                    DifficultyGenerator.generateBaseProperties(properties, difficulty);
                    this.close();
                }, translation, new ArrayList<>()));
            }
        } catch (Exception exception) {
        }
        try {
            this.addSelectableChild((Element) this.listField.get(this));
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    public void updateChanges() {}
}
