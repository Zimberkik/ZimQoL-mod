package com.zimberkik.zimqol.event;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.lwjgl.glfw.GLFW;

public class KeyHandler {
    public static final KeyBinding FULLBRIGHT_KEY = new KeyBinding("key.zimqol.fullbright", GLFW.GLFW_KEY_G, "key.categories.zimqol");
    public static final KeyBinding NO_FOG_KEY = new KeyBinding("key.zimqol.no_fog", GLFW.GLFW_KEY_O, "key.categories.zimqol");
    public static final KeyBinding SUPER_JUMP_KEY = new KeyBinding("key.zimqol.super_jump", GLFW.GLFW_KEY_UNKNOWN, "key.categories.zimqol");

    public static boolean isFullbright = false;
    public static boolean isNoFog = false;

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        if (FULLBRIGHT_KEY.consumeClick()) {
            isFullbright = !isFullbright;
            if (isFullbright) {
                Minecraft.getInstance().options.gamma = 10.0;
            } else {
                Minecraft.getInstance().options.gamma = 1.0;
            }
        }

        if (NO_FOG_KEY.consumeClick()) {
            isNoFog = !isNoFog;
        }
    }
}