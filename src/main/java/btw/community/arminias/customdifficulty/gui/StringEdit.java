package btw.community.arminias.customdifficulty.gui;

import emi.dev.emi.emi.EmiPort;
import emi.shims.java.net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.src.Minecraft;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class StringEdit {
    //private static final Pattern NUMBER = Pattern.compile("^-?[0-9]*(.[0-9]*)?$");
    public final TextFieldWidget text;

    public StringEdit(int width, Supplier<String> getter, Consumer<String> setter) {
        Minecraft client = Minecraft.getMinecraft();
        this.text = new TextFieldWidget(client.fontRenderer, 0, 0, width - 14, 18, EmiPort.literal(""));
        this.text.setText(getter.get());
        this.text.setChangedListener(string -> {
            try {
                if (string.isEmpty()) {
                    setter.accept("");
                } else {
                    setter.accept(string);
                }
            } catch (Exception exception) {
                // empty catch block
            }
        });
        //this.text.setTextPredicate(s -> NUMBER.matcher((CharSequence)s).matches());
    }

    public boolean contains(int x, int y) {
        return x > this.text.x && y > this.text.y && y < this.text.y + this.text.getHeight();
    }


    public void setPosition(int x, int y) {
        this.text.x = x + 1;
        this.text.y = y + 1;
    }
}

