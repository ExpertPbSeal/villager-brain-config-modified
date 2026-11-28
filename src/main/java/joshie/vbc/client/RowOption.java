package joshie.vbc.client;

import com.google.common.collect.ImmutableSet;
import dev.isxander.yacl3.api.ButtonOption;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.OptionFlag;
import dev.isxander.yacl3.api.StateManager;
import dev.isxander.yacl3.impl.OptionImpl;
import net.minecraft.network.chat.Component;
import org.apache.commons.lang3.Validate;

import java.util.ArrayList;
import java.util.List;


public final class RowOption extends OptionImpl<Row> {
    private RowOption(Row row, ImmutableSet<OptionFlag> flags) {
        super(Component.empty(), pending -> OptionDescription.EMPTY, option -> new RowController(option, row),
                new RowStateManager(row), true, flags, List.of());
    }

    public static Option<Row> create(Row row, OptionFlag... flags) {
        return new RowOption(row, ImmutableSet.copyOf(flags));
    }

    private static final class RowStateManager implements StateManager<Row> {
        private final Row row;
        private final List<Option<?>> fields;
        private final List<StateListener<Row>> listeners = new ArrayList<>();

        private RowStateManager(Row row) {
            this.row = row;
            this.fields = row.slots().stream()
                    .<Option<?>>map(Row.Slot::option)
                    .filter(option -> !(option instanceof ButtonOption))
                    .toList();
            for (Option<?> field : fields) {
                field.stateManager().addListener((oldValue, newValue) -> fire());
            }
        }

        @Override
        public void set(Row value) {
            Validate.notNull(value, "`value` cannot be null");
            Validate.isTrue(value.slots().equals(row.slots()), "A row cannot replace its slots");
            fire();
        }

        @Override
        public Row get() {
            return row;
        }

        @Override
        public void apply() {
            for (Option<?> field : fields) {
                field.applyValue();
            }
        }

        @Override
        public void resetToDefault(ResetAction action) {
            for (Option<?> field : fields) {
                field.stateManager().resetToDefault(action);
            }
        }

        @Override
        public void sync() {
            for (Option<?> field : fields) {
                field.stateManager().sync();
            }
        }

        @Override
        public boolean isSynced() {
            return fields.stream().allMatch(field -> field.stateManager().isSynced());
        }

        @Override
        public boolean isDefault() {
            return fields.stream().allMatch(field -> field.stateManager().isDefault());
        }

        @Override
        public void addListener(StateListener<Row> stateListener) {
            Validate.notNull(stateListener, "`stateListener` cannot be null");
            listeners.add(stateListener);
        }

        private void fire() {
            for (StateListener<Row> listener : listeners) {
                listener.onStateChange(row, row);
            }
        }
    }
}
