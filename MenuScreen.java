package com.example.myhud;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    public MenuScreen() {
        super(Text.literal("MyHUD"));
    }

    @Override
    protected void init() {
        int x = width / 2 - 75;
        int y = height / 2 - 80;
        for (int i = 0; i < MyHud.NAMES.length; i++) {
            final int n = i;
            addDrawableChild(ButtonWidget.builder(label(n), b -> {
                MyHud.ON[n] = !MyHud.ON[n];
                b.setMessage(label(n));
            }).dimensions(x, y + i * 22, 150, 20).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Змінити колір"),
                b -> MyHud.theme = (MyHud.theme + 1) % MyHud.COLORS.length)
                .dimensions(x, y + MyHud.NAMES.length * 22 + 6, 150, 20).build());
    }

    private Text label(int i) {
        return Text.literal(MyHud.NAMES[i] + (MyHud.ON[i] ? ": увімк." : ": вимк."));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
