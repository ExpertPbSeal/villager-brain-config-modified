package joshie.vbc.client;

import dev.isxander.yacl3.api.LabelOption;
import dev.isxander.yacl3.api.utils.Dimension;
import dev.isxander.yacl3.gui.AbstractWidget;
import dev.isxander.yacl3.gui.YACLScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarrationElementOutput;

import java.util.List;
import java.util.Locale;


public final class RowElement extends AbstractWidget {
    private static final int ACTION_WIDTH = 20;

    private final Row row;
    private final List<AbstractWidget> parts;

    RowElement(Row row, YACLScreen screen, Dimension<Integer> dim) {
        super(dim);
        this.row = row;
        this.parts = row.slots().stream()
                .map(slot -> slot.option().controller().provideWidget(screen, dim))
                .toList();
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
        int shares = 0;
        int fixed = 0;
        for (Row.Slot slot : row.slots()) {
            if (slot.shares() == 0) {
                fixed += ACTION_WIDTH;
            } else {
                shares += slot.shares();
            }
        }
        int available = dim.width() - fixed;
        int usedShares = 0;
        int usedWidth = 0;
        int x = dim.x();
        for (int i = 0; i < parts.size(); i++) {
            Row.Slot slot = row.slots().get(i);
            int column;
            if (slot.shares() == 0) {
                column = ACTION_WIDTH;
            } else {
                usedShares += slot.shares();
                column = usedShares == shares ? available - usedWidth : available * slot.shares() / shares;
                usedWidth += column;
            }
            int left = x;
            int width = column;
            int y = dim.y();
            if (slot.option() instanceof LabelOption) {
                int text = textRenderer.width(slot.option().controller().formatValue());
                width = text + 8;
                left = x + column - text - 9;
                y = dim.y() + 3;
            }
            parts.get(i).setDimension(Dimension.ofInt(left, y, width, dim.height()));
            x += column;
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
        String lower = query.toLowerCase(Locale.ROOT);
        for (Row.Slot slot : row.slots()) {
            if (slot.shares() == 0 || slot.option() instanceof LabelOption) {
                continue;
            }
            if (slot.option().controller().formatValue().getString().toLowerCase(Locale.ROOT).contains(lower)) {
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
