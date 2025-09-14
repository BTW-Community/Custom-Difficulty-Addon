package btw.community.arminias.customdifficulty.gui;

import emi.dev.emi.emi.screen.ConfigScreen;
import emi.dev.emi.emi.screen.widget.config.ConfigEntryWidget;
import emi.shims.java.net.minecraft.client.gui.tooltip.TooltipComponent;
import emi.shims.java.net.minecraft.text.Text;

import java.util.List;
import java.util.function.Supplier;

public class FloatWidget extends ConfigEntryWidget {
    public final DoubleEdit edit;

    public FloatWidget(Text name, List<TooltipComponent> tooltip, Supplier<String> search, ConfigScreen.Mutator<Float> mutator) {
        super(name, tooltip, search, 20);
        this.edit = new DoubleEdit(150, () -> (Float)mutator.get(), i -> mutator.set((float) i));
        this.setChildren(List.of(this.edit.text, this.edit.up, this.edit.down));
    }

    @Override
    public void update(int y, int x, int width, int height) {
        int right = x + width;
        this.edit.setPosition(right - 150, y);
    }
}
