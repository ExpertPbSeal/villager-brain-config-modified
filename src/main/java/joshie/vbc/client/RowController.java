package joshie.vbc.client;

import dev.isxander.yacl3.api.Controller;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.utils.Dimension;
import dev.isxander.yacl3.gui.AbstractWidget;
import dev.isxander.yacl3.gui.YACLScreen;
import net.minecraft.network.chat.Component;

public final class RowController implements Controller<Row> {
    private final Option<Row> option;
    private final Row row;

    RowController(Option<Row> option, Row row) {
        this.option = option;
        this.row = row;
    }

    @Override
    public Option<Row> option() {
        return option;
    }

    @Override
    public Component formatValue() {
        return Component.empty();
    }

    @Override
    public AbstractWidget provideWidget(YACLScreen screen, Dimension<Integer> widgetDimension) {
        return new RowElement(row, screen, widgetDimension);
    }
}
