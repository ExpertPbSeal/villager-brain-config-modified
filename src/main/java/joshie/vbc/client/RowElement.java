package joshie.vbc.client;

import dev.isxander.yacl3.api.utils.Dimension;
import dev.isxander.yacl3.gui.AbstractWidget;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarrationElementOutput;

import java.util.List;


public final class RowElement extends AbstractWidget {
    private static final int ACTION_WIDTH = 20;

    private final List<AbstractWidget> parts;
    private final boolean action;

    RowElement(List<AbstractWidget> parts, boolean action, Dimension<Integer> dim) {
        super(dim);
        this.parts = parts;
        this.action = action;
        setDimension(dim);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        for (AbstractWidget part : parts) {
            part.render(graphics, mouseX, mouseY, delta);
        }
    }

    @Override
    public void setDimension(Dimension<Integer> dim) {
        int fields = action ? parts.size() - 1 : parts.size();
        int available = dim.width() - (action ? ACTION_WIDTH : 0);
        int base = fields == 0 ? 0 : available / fields;
        int x = dim.x();
        for (int i = 0; i < fields; i++) {
            int width = i == fields - 1 ? available - base * (fields - 1) : base;
            parts.get(i).setDimension(Dimension.ofInt(x, dim.y(), width, dim.height()));
            x += width;
        }
        if (action) {
            parts.get(parts.size() - 1).setDimension(Dimension.ofInt(x, dim.y(), ACTION_WIDTH, dim.height()));
        }
        super.setDimension(dim);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        for (AbstractWidget part : parts) {
            part.setFocused(false);
        }
        for (AbstractWidget part : parts) {
            if (part.mouseClicked(mouseX, mouseY, button)) {
                part.setFocused(true);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        boolean handled = false;
        for (AbstractWidget part : parts) {
            handled |= part.keyPressed(keyCode, scanCode, modifiers);
        }
        return handled;
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        boolean handled = false;
        for (AbstractWidget part : parts) {
            handled |= part.charTyped(codePoint, modifiers);
        }
        return handled;
    }

    @Override
    public void setFocused(boolean focused) {
    }

    @Override
    public boolean isFocused() {
        return false;
    }

    @Override
    public void unfocus() {
        for (AbstractWidget part : parts) {
            part.unfocus();
        }
    }

    @Override
    public boolean matchesSearch(String query) {
        for (AbstractWidget part : parts) {
            if (part.matchesSearch(query)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void updateNarration(NarrationElementOutput builder) {
        for (AbstractWidget part : parts) {
            part.updateNarration(builder);
        }
    }
}
