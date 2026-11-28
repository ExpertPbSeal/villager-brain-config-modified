package joshie.vbc.client;

import dev.isxander.yacl3.api.Option;

import java.util.List;


public record Row(List<Slot> slots) {
    public record Slot(Option<?> option, int shares) {
    }

    public Row {
        slots = List.copyOf(slots);
    }

    public static Row of(Slot... slots) {
        return new Row(List.of(slots));
    }

    public static Slot wide(Option<?> option) {
        return new Slot(option, 3);
    }

    public static Slot narrow(Option<?> option) {
        return new Slot(option, 1);
    }

    public static Slot fixed(Option<?> option) {
        return new Slot(option, 0);
    }
}
