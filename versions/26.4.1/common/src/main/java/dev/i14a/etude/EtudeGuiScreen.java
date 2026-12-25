package dev.i14a.etude;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class EtudeGuiScreen extends Screen {
    private final Screen parent;
    private final EtudeGui gui;

    public EtudeGuiScreen(Screen parent) {
        super(Component.literal("Etude"));
        this.parent = parent;
        this.gui = new EtudeGui(
                () -> VersionShim.setScreen(EtudeConfigScreen.create(parent)),
                () -> VersionShim.setScreen(parent));
    }

    @Override
    public void extractRenderState(net.minecraft.client.gui.GuiGraphicsExtractor graphics) {
        var minecraft = net.minecraft.client.Minecraft.getInstance();
        int mouseX = (int) minecraft.mouseHandler.getScaledXPos(minecraft.getWindow());
        int mouseY = (int) minecraft.mouseHandler.getScaledYPos(minecraft.getWindow());
        gui.render(VersionShim.canvas(graphics), mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        return gui.click(VersionShim.canvas(null), event.x(), event.y(),
                        event.button() == 1 ? 0 : event.button() == 3 ? 1 : 2)
                || super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        return gui.drag(VersionShim.canvas(null), event.x(), event.y()) || super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        gui.release();
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        gui.scroll(VersionShim.canvas(null), mouseX, mouseY, scrollY);
        return true;
    }

    @Override
    public boolean charTyped(net.minecraft.client.input.CharacterEvent event) {
        return gui.type((char) event.codepoint()) || super.charTyped(event);
    }

    @Override
    public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
        if ((event.key() == 257 || event.key() == 335) && gui.enter()) {
            return true;
        }
        if (event.key() == 259 && gui.backspace()) {
            return true;
        }
        char c = keyToChar(event.key());
        if (c != 0 && gui.type(c)) {
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean capturesInput() {
        return true;
    }

    @Override
    protected void init() {
        super.init();
        setInitialFocus(this);
    }

    private static char keyToChar(int key) {
        if (key >= 65 && key <= 90) {
            return (char) (key + 32);
        }
        if (key >= 48 && key <= 57) {
            return (char) key;
        }
        if (key >= 320 && key <= 329) {
            return (char) ('0' + key - 320);
        }
        return switch (key) {
            case 45 -> '-';
            case 46 -> '.';
            case 32 -> ' ';
            default -> 0;
        };
    }

    @Override
    public boolean isFocused() {
        return true;
    }

    @Override
    public void setFocused(boolean focused) {
    }

    @Override
    public void onClose() {
        VersionShim.setScreen(parent);
    }
}
