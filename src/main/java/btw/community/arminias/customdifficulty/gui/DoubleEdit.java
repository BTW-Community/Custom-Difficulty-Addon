package btw.community.arminias.customdifficulty.gui;

import emi.dev.emi.emi.EmiPort;
import emi.dev.emi.emi.input.EmiInput;
import emi.dev.emi.emi.screen.widget.SizedButtonWidget;
import emi.shims.java.net.minecraft.client.gui.widget.ButtonWidget;
import emi.shims.java.net.minecraft.client.gui.widget.TextFieldWidget;

import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.regex.Pattern;
import net.minecraft.src.Minecraft;

public class DoubleEdit {
    private static final Pattern NUMBER = Pattern.compile("^-?[0-9]*(.[0-9]*)?$");
    public final TextFieldWidget text;
    public final ButtonWidget up;
    public final ButtonWidget down;

    public DoubleEdit(int width, DoubleSupplier getter, DoubleConsumer setter) {
        Minecraft client = Minecraft.getMinecraft();
        this.text = new TextFieldWidget(client.fontRenderer, 0, 0, width - 14, 18, EmiPort.literal(""));
        this.text.setText("" + getter.getAsDouble());
        this.text.setChangedListener(string -> {
            try {
                if (string.trim().isEmpty()) {
                    setter.accept(0);
                } else {
                    setter.accept(Double.parseDouble(string));
                }
            } catch (Exception exception) {
                // empty catch block
            }
        });
        this.text.setTextPredicate(s -> NUMBER.matcher((CharSequence)s).matches());
        this.up = new SizedButtonWidget(150, 0, 12, 10, 232, 48, () -> true, button -> {
            setter.accept(getter.getAsDouble() + this.getInc());
            this.text.setText("" + (float) Math.round(getter.getAsDouble() * 10000) / 10000.0F);
        });
        this.down = new SizedButtonWidget(150, 10, 12, 10, 244, 48, () -> true, button -> {
            setter.accept(getter.getAsDouble() - this.getInc());
            this.text.setText("" + (float) Math.round(getter.getAsDouble() * 10000) / 10000.0F);
        });
    }

    public boolean contains(int x, int y) {
        return x > this.text.x && x < this.up.x + this.up.getWidth() && y > this.text.y && y < this.text.y + this.text.getHeight();
    }

    public double getInc() {
        if (EmiInput.isShiftDown()) {
            return 1.0F;
        }
        if (EmiInput.isControlDown()) {
            return 0.5F;
        }
        return 0.1F;
    }

    public void setPosition(int x, int y) {
        this.text.x = x + 1;
        this.text.y = y + 1;
        this.up.x = x + this.text.getWidth() + 2;
        this.up.y = y;
        this.down.x = this.up.x;
        this.down.y = y + 10;
    }
}

