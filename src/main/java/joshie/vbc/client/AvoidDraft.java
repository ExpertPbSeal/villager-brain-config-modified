package joshie.vbc.client;

public final class AvoidDraft {
    private String block;
    private String radius;
    private String penalty;

    public AvoidDraft(String block, String radius, String penalty) {
        this.block = block;
        this.radius = radius;
        this.penalty = penalty;
    }

    public String block() {
        return block;
    }

    public void block(String block) {
        this.block = block;
    }

    public String radius() {
        return radius;
    }

    public void radius(String radius) {
        this.radius = radius;
    }

    public String penalty() {
        return penalty;
    }

    public void penalty(String penalty) {
        this.penalty = penalty;
    }
}
