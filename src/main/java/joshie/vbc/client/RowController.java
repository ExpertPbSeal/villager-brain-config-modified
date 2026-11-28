package joshie.vbc.client;

import dev.isxander.yacl3.api.ButtonOption;
import dev.isxander.yacl3.api.Controller;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.utils.Dimension;
import dev.isxander.yacl3.gui.AbstractWidget;
import dev.isxander.yacl3.gui.YACLScreen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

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
        List<AbstractWidget> widgets = new ArrayList<>();
        for (Option<?> part : row.parts()) {
            widgets.add(part.controller().provideWidget(screen, widgetDimension));
        }
        boolean action = !row.parts().isEmpty() && row.parts().get(row.parts().size() - 1) instanceof ButtonOption;
        return new RowElement(widgets, action, widgetDimension);
    }
}
