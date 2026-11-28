package joshie.vbc.client;

import dev.isxander.yacl3.api.Option;

import java.util.List;


public record Row(List<Option<?>> parts) {
    public Row {
        parts = List.copyOf(parts);
    }

    public static Row of(Option<?>... parts) {
        return new Row(List.of(parts));
    }
}
