package pl.gazikclient;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class GazikClientDashboardScreen extends Screen {
    private enum Page { HOME, HUD, TEXT, TAB, FRIENDS }
    private Page page = Page.HOME;

    public GazikClientDashboardScreen() {
        super(Text.literal("GazikClient"));
    }

    @Override
    protected void init() {
        clearChildren();
        int center = width / 2;
        int top = height / 2 - 84;

        if (page == Page.HOME) {
            addDrawableChild(ButtonWidget.builder(Text.literal("⚙  Konfiguracja"), b -> {
                page = Page.HUD; init();
            }).dimensions(center - 110, top + 50, 220, 30).build());

            addDrawableChild(ButtonWidget.builder(Text.literal("▦\\nHUD-y"), b -> {
                page = Page.HUD; init();
            }).dimensions(center - 110, top + 88, 70, 38).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("T\\nTekst"), b -> {
                page = Page.TEXT; init();
            }).dimensions(center - 36, top + 88, 70, 38).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("▤\\nTAB"), b -> {
                page = Page.TAB; init();
            }).dimensions(center + 38, top + 88, 72, 38).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("♧  Znajomi"), b -> {
                page = Page.FRIENDS; init();
            }).dimensions(center - 110, top + 134, 220, 28).build());
        } else {
            addDrawableChild(ButtonWidget.builder(Text.literal("←  Wróć"), b -> {
                page = Page.HOME; init();
            }).dimensions(center - 110, top + 150, 220, 24).build());

            if (page == Page.HUD) {
                addToggle("FPS Counter", () -> ClientConfig.get().showFps, v -> ClientConfig.get().showFps = v,
                    center - 110, top + 52);
                addToggle("Coordinates", () -> ClientConfig.get().showCoords, v -> ClientConfig.get().showCoords = v,
                    center - 110, top + 82);
                addToggle("Keystrokes", () -> ClientConfig.get().showKeystrokes, v -> ClientConfig.get().showKeystrokes = v,
                    center - 110, top + 112);
            } else if (page == Page.TEXT) {
                addToggle("Low Fire", () -> ClientConfig.get().lowFire, v -> ClientConfig.get().lowFire = v,
                    center - 110, top + 52);
                addToggle("Low Shield", () -> ClientConfig.get().lowShield, v -> ClientConfig.get().lowShield = v,
                    center - 110, top + 82);
                addToggle("Toggle Sprint", () -> ClientConfig.get().toggleSprint, v -> ClientConfig.get().toggleSprint = v,
                    center - 110, top + 112);
            } else if (page == Page.TAB) {
                addDrawableChild(ButtonWidget.builder(Text.literal("Ustawienia TAB — w przygotowaniu"), b -> {})
                    .dimensions(center - 110, top + 66, 220, 24).build());
            } else if (page == Page.FRIENDS) {
                addDrawableChild(ButtonWidget.builder(Text.literal("Lista znajomych — w przygotowaniu"), b -> {})
                    .dimensions(center - 110, top + 66, 220, 24).build());
            }
        }
    }

    private void addToggle(String name, java.util.function.Supplier<Boolean> get,
                           java.util.function.Consumer<Boolean> set, int x, int y) {
        addDrawableChild(ButtonWidget.builder(toggleLabel(name, get.get()), b -> {
            set.accept(!get.get());
            ClientConfig.save();
            b.setMessage(toggleLabel(name, get.get()));
        }).dimensions(x, y, 220, 24).build());
    }

    private Text toggleLabel(String name, boolean enabled) {
        return Text.literal(name + ": " + (enabled ? "§aWŁ." : "§cWYŁ."));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);

        int center = width / 2;
        int top = height / 2 - 84;

        // Small floating dashboard, styled after the supplied reference image.
        if (page == Page.HOME) {
            context.drawCenteredTextWithShadow(textRenderer,
                Text.literal("§c§lGAZIK §fCLIENT"),
                center, top + 10, 0xFFFF7100);
            context.drawCenteredTextWithShadow(textRenderer,
                Text.literal("Konfiguracja klienta"), center, top + 31, 0xFFFF7A18);
        } else {
            context.drawCenteredTextWithShadow(textRenderer,
                Text.literal("§6GazikClient §8/ §f" + page.name()),
                center, top + 18, 0xFFFFFFFF);
        }
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() { return false; }
}
