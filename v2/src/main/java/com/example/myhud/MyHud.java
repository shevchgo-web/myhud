package com.example.myhud;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.util.Identifier;
import net.minecraft.entity.effect.StatusEffectInstance;
import org.lwjgl.glfw.GLFW;

public class MyHud implements ClientModInitializer {
    public static final String[] NAMES = {"FPS", "Координати", "Пінг", "Keystrokes", "Броня", "Ефекти"};
    public static final boolean[] ON = {true, true, true, true, true, true};
    public static final int[] COLORS = {0xFF55FFFF, 0xFFFF55FF, 0xFF55FF55, 0xFFFFAA00};
    public static int theme = 0;

    @Override
    public void onInitializeClient() {
        KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Меню MyHUD", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyBinding.Category.create(Identifier.of("myhud", "main"))));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.wasPressed()) mc.setScreen(new MenuScreen());
        });
        HudElementRegistry.addLast(Identifier.of("myhud", "hud"), (ctx, tick) -> render(ctx));
    }

    private void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        int y = 5;
        if (ON[0]) y = line(ctx, "FPS: " + mc.getCurrentFps(), y);
        if (ON[1]) y = line(ctx, "XYZ: " + mc.player.getBlockPos().toShortString(), y);
        if (ON[2] && mc.getNetworkHandler() != null) {
            var entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (entry != null) y = line(ctx, "Пінг: " + entry.getLatency() + " мс", y);
        }
        if (ON[5]) {
            for (StatusEffectInstance e : mc.player.getStatusEffects()) {
                String time = e.isInfinite() ? "∞" : e.getDuration() / 20 + " с";
                y = line(ctx, e.getEffectType().value().getName().getString()
                        + " " + (e.getAmplifier() + 1) + " (" + time + ")", y);
            }
        }
        if (ON[3]) {
            var o = mc.options;
            key(ctx, "W", 27, y, o.forwardKey);
            key(ctx, "A", 5, y + 22, o.leftKey);
            key(ctx, "S", 27, y + 22, o.backKey);
            key(ctx, "D", 49, y + 22, o.rightKey);
        }
        if (ON[4]) {
            int x = ctx.getScaledWindowWidth() - 22;
            int ay = 5;
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                    EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                var stack = mc.player.getEquippedStack(slot);
                ctx.drawItem(stack, x, ay);
                ctx.drawStackOverlay(mc.textRenderer, stack, x, ay);
                ay += 18;
            }
        }
    }

    private int line(DrawContext ctx, String text, int y) {
        ctx.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, text, 5, y, COLORS[theme]);
        return y + 11;
    }

    private void key(DrawContext ctx, String label, int x, int y, KeyBinding k) {
        ctx.fill(x, y, x + 20, y + 20, k.isPressed() ? 0xAAFFFFFF : 0x88000000);
        ctx.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, label, x + 7, y + 6, COLORS[theme]);
    }
}
