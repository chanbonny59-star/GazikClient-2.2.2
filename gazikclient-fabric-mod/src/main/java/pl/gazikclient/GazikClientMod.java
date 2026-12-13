package pl.gazikclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class GazikClientMod implements ClientModInitializer {
    public static KeyBinding MENU_KEY;

    @Override
    public void onInitializeClient() {
        ClientConfig.load();
        MENU_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.gazikclient.menu",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_RIGHT_SHIFT,
            KeyBinding.MISC_CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            boolean openMenu = false;
            while (MENU_KEY.wasPressed()) openMenu = !openMenu;

            // RIGHT SHIFT opens the unified GazikClient menu.
            // All client options are available from this one dashboard.
            if (openMenu) {
                if (client.currentScreen instanceof GazikClientDashboardScreen) client.setScreen(null);
                else client.setScreen(new GazikClientDashboardScreen());
            }
            if (ClientConfig.get().toggleSprint && client.player != null && client.options.forwardKey.isPressed()
                    && !client.options.sneakKey.isPressed()) {
                client.player.setSprinting(true);
            }
        });

        HudRenderCallback.EVENT.register((context, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.options.hudHidden) return;
            ClientConfig cfg = ClientConfig.get();
            int y = 8;
            if (cfg.showFps) {
                context.drawTextWithShadow(client.textRenderer, "FPS: " + client.getCurrentFps(), 8, y, 0xFFFFFF);
                y += 11;
            }
            if (cfg.showCoords) {
                var p = client.player.getBlockPos();
                context.drawTextWithShadow(client.textRenderer,
                    "XYZ: " + p.getX() + " / " + p.getY() + " / " + p.getZ(), 8, y, 0xFFFFFF);
            }
            if (cfg.showKeystrokes) {
                int x = client.getWindow().getScaledWidth() - 74;
                int baseY = client.getWindow().getScaledHeight() - 62;
                drawKey(context, client, "W", client.options.forwardKey, x + 24, baseY);
                drawKey(context, client, "A", client.options.leftKey, x, baseY + 22);
                drawKey(context, client, "S", client.options.backKey, x + 24, baseY + 22);
                drawKey(context, client, "D", client.options.rightKey, x + 48, baseY + 22);
                drawKey(context, client, "JUMP", client.options.jumpKey, x + 8, baseY + 44);
            }
        });
    }

    private static void drawKey(net.minecraft.client.gui.DrawContext ctx, MinecraftClient client,
                                String label, KeyBinding key, int x, int y) {
        int color = key.isPressed() ? 0xAAE52E48 : 0xAA111116;
        ctx.fill(x, y, x + (label.equals("JUMP") ? 56 : 20), y + 18, color);
        ctx.drawCenteredTextWithShadow(client.textRenderer, label,
            x + (label.equals("JUMP") ? 28 : 10), y + 5, 0xFFFFFF);
    }
}
