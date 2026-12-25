package dev.i14a.etude;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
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
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        gui.render(VersionShim.canvas(graphics), mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return gui.click(VersionShim.canvas(null), mouseX, mouseY, button)
                || super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        return gui.drag(VersionShim.canvas(null), mouseX, mouseY) || super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        gui.release();
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        gui.scroll(VersionShim.canvas(null), mouseX, mouseY, scrollY);
        return true;
    }

    @Override
    public boolean charTyped(char c, int modifiers) {
        return gui.type(c) || super.charTyped(c, modifiers);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if ((keyCode == 257 || keyCode == 335) && gui.enter()) {
            return true;
        }
        if (keyCode == 259 && gui.backspace()) {
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void onClose() {
        VersionShim.setScreen(parent);
    }
}
