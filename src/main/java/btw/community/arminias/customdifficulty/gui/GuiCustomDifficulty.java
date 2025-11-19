package btw.community.arminias.customdifficulty.gui;

import btw.world.util.difficulty.DifficultyParam;
import emi.dev.emi.emi.EmiPort;
import emi.dev.emi.emi.api.widget.TextWidget;
import emi.dev.emi.emi.screen.ConfigScreen;
import emi.dev.emi.emi.screen.widget.config.*;
import emi.shims.java.net.minecraft.text.MutableText;
import emi.shims.java.net.minecraft.text.TextImpl;
import net.minecraft.src.GuiScreen;
import net.minecraft.src.Minecraft;

import java.lang.reflect.Field;
import java.util.*;
import java.util.function.Supplier;

public class GuiCustomDifficulty extends ConfigScreen {
    private GuiScreen parentScreen;
    public HashMap<String, Object> properties;
    private Runnable onClose;
    private Field searchField;
    {
        try {
            searchField = ConfigScreen.class.getDeclaredField("search");
            searchField.setAccessible(true);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        }
    }

    public GuiCustomDifficulty(GuiScreen originalGui, HashMap<String, Object> properties) {
        super(originalGui);
        this.parentScreen = originalGui;
        this.properties = properties;
    }

    public GuiCustomDifficulty(GuiScreen originalGui, HashMap<String, Object> properties, Runnable onClose) {
        this(originalGui, properties);
        this.onClose = onClose;
    }

    @Override
    public void initGui() {
        super.initGui();
    }

    @Override
    protected void init() {
        int scroll = 0;
        String query = "";
        this.list = new ListWidget(this.client, this.width, this.height, 40, this.height - 60);
        this.addDrawable(new TextWidget(new TextImpl(() -> "Custom Difficulty Config", ""), this.width / 2 - 55, 16, 0xffffff, false));
        int w = Math.min(400, this.width - 40) / 4 * 4;
        int x = (this.width - w) / 2;
        try {
            this.searchField.set(this, new ConfigSearch(x + 3, this.height - 51, w / 2 - 4, 18));
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
        try {
            this.addDrawable(((ConfigSearch) this.searchField.get(this)).field);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
        this.addDrawableChild(EmiPort.newButton(x + w / 2 + 2, this.height - 30, w / 2 - 2, 20, EmiPort.translatable("gui.done"), button -> this.close()));
        this.addDrawableChild(EmiPort.newButton(x + w / 2 + 2, this.height - 52, w / 2 - 24, 20, EmiPort.translatable("screen.emi.presets"), button -> {
            Minecraft client = Minecraft.getMinecraft();
            client.displayGuiScreen(new ConfigDifficultyPresetScreen(this));
        }));
        try {
            this.addSelectableChild(((ConfigSearch) this.searchField.get(this)).field);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
        try {
            Supplier<String> searchSupplier = () -> {
                try {
                    return ((ConfigSearch) this.searchField.get(this)).getSearch();
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            };
            for (Map.Entry<String, Object> entry : this.properties.entrySet()) {
                if (entry.getKey().equals("name") || entry.getKey().equals(DifficultyParam.CanDifficultyBeChanged.class.getSimpleName())) {
                    continue;
                }
                MutableText translation = EmiPort.translatable("customdiff.config." + entry.getKey());
                ConfigEntryWidget entryWidget = null;
                if (entry.getValue() instanceof Boolean) {
                    entryWidget = new BooleanWidget(translation, new ArrayList<>(), searchSupplier, new Mutator<>() {

                        @Override
                        public Boolean getValue() {
                            return (Boolean) entry.getValue();
                        }

                        @Override
                        public void setValue(Boolean value) {
                            entry.setValue(value);
                        }
                    });
                } else if (entry.getValue() instanceof Integer) {
                    entryWidget = new IntWidget(translation, new ArrayList<>(), searchSupplier, new Mutator<>() {

                        @Override
                        public Integer getValue() {
                            return (Integer) entry.getValue();
                        }

                        @Override
                        public void setValue(Integer value) {
                            entry.setValue(value);
                        }
                    });
                } else if (entry.getValue() instanceof Float) {
                    entryWidget = new FloatWidget(translation, new ArrayList<>(), searchSupplier, new Mutator<>() {

                        @Override
                        public Float getValue() {
                            return (Float) entry.getValue();
                        }

                        @Override
                        public void setValue(Float value) {
                            entry.setValue(value);
                        }
                    });
                } else if (entry.getValue() instanceof Double) {
                    entryWidget = new DoubleWidget(translation, new ArrayList<>(), searchSupplier, new Mutator<>() {

                        @Override
                        public Double getValue() {
                            return (Double) entry.getValue();
                        }

                        @Override
                        public void setValue(Double value) {
                            entry.setValue(value);
                        }
                    });
                } else if (entry.getValue() instanceof String) {
                    entryWidget = new StringWidget(translation, new ArrayList<>(), searchSupplier, new Mutator<>() {

                        @Override
                        public String getValue() {
                            return (String) entry.getValue();
                        }

                        @Override
                        public void setValue(String value) {
                            entry.setValue(value);
                        }
                    });
                }
                if (entryWidget != null) {
                    entryWidget.group = null;
                    this.list.addEntry(entryWidget);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        this.addSelectableChild(this.list);
        this.list.setScrollAmount(scroll);
        try {
            ((ConfigSearch) this.searchField.get(this)).setText(query);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    public void updateChanges() {}

    @Override
    public void close() {
        if (this.onClose != null) {
            this.onClose.run();
        }
        super.close();
    }

    /*@Override
    public void drawScreen(int i, int j, float f) {
        this.drawDefaultBackground();
        this.drawCenteredString(this.fontRenderer, "Custom Difficulty", this.width / 2, 40, 0xffffff);
        super.drawScreen(i, j, f);
    }*/
}