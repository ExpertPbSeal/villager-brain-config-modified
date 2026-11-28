package joshie.vbc.client;

public final class PenaltyDraft {
    private String key;
    private String value;

    public PenaltyDraft(String key, String value) {
        this.key = key;
        this.value = value;
    }

    public String key() {
        return key;
    }

    public void key(String key) {
        this.key = key;
    }

    public String value() {
        return value;
    }

    public void value(String value) {
        this.value = value;
    }
}
