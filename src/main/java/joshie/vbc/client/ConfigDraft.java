package joshie.vbc.client;

import joshie.vbc.config.ConfigManager;
import joshie.vbc.config.ModConfig;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ConfigDraft {
    public record Result(ModConfig config, List<String> errors) {
        public boolean ok() {
            return errors.isEmpty();
        }
    }

    public static final class Section {
        @Nullable
        private final ModConfig original;
        private List<PenaltyDraft> walkOn;
        private List<PenaltyDraft> walkThrough;
        private List<PenaltyDraft> actions;
        private List<AvoidDraft> avoids;

        private Section(@Nullable ModConfig original) {
            this.original = original;
            if (original == null) {
                this.walkOn = new ArrayList<>();
                this.walkThrough = new ArrayList<>();
                this.actions = new ArrayList<>();
                this.avoids = new ArrayList<>();
            } else {
                this.walkOn = ConfigTextFormat.toPenaltyDrafts(original.walkOnBlockPenalties);
                this.walkThrough = ConfigTextFormat.toPenaltyDrafts(original.walkThroughBlockPenalties);
                this.actions = ConfigTextFormat.toPenaltyDrafts(original.actionsPenalties);
                this.avoids = ConfigTextFormat.toAvoidDrafts(original.avoids);
            }
        }

        public List<PenaltyDraft> walkOn() {
            return walkOn;
        }

        public List<PenaltyDraft> walkThrough() {
            return walkThrough;
        }

        public List<PenaltyDraft> actions() {
            return actions;
        }

        public List<AvoidDraft> avoids() {
            return avoids;
        }

        public boolean hasEntries() {
            return !walkOn.isEmpty() || !walkThrough.isEmpty() || !actions.isEmpty() || !avoids.isEmpty();
        }

        public boolean hasDefault() {
            return hasDefault(walkOn) || hasDefault(walkThrough);
        }

        @Nullable
        public ModConfig original() {
            return original;
        }

        private static boolean hasDefault(List<PenaltyDraft> entries) {
            return entries.stream().anyMatch(entry -> entry.key().trim().equals("default"));
        }
    }

    private final ModConfig source;
    private final int initialMaxFallDistance;
    private final boolean initialBanWorkStroll;
    private final int initialIdleWalkTargetInterval;
    private final boolean initialIdleIntervalCoversLookTarget;
    private int maxFallDistance;
    private boolean banWorkStroll;
    private int idleWalkTargetInterval;
    private boolean idleIntervalCoversLookTarget;
    private final Section global;
    private final Map<String, Section> professions = new LinkedHashMap<>();

    private ConfigDraft(ModConfig source) {
        this.source = source;
        this.initialMaxFallDistance = source.maxFallDistance;
        this.initialBanWorkStroll = source.banWorkStroll;
        this.initialIdleWalkTargetInterval = source.idleWalkTargetInterval;
        this.initialIdleIntervalCoversLookTarget = source.idleIntervalCoversLookTarget;
        this.maxFallDistance = source.maxFallDistance;
        this.banWorkStroll = source.banWorkStroll;
        this.idleWalkTargetInterval = source.idleWalkTargetInterval;
        this.idleIntervalCoversLookTarget = source.idleIntervalCoversLookTarget;
        this.global = new Section(source);
        for (Map.Entry<String, ModConfig> entry : source.professions.entrySet()) {
            professions.put(entry.getKey(), new Section(entry.getValue()));
        }
    }

    public static ConfigDraft load() {
        return new ConfigDraft(ConfigManager.loadForEditing());
    }

    public int initialMaxFallDistance() {
        return initialMaxFallDistance;
    }

    public int maxFallDistance() {
        return maxFallDistance;
    }

    public void setMaxFallDistance(int value) {
        this.maxFallDistance = value;
    }

    public boolean initialBanWorkStroll() {
        return initialBanWorkStroll;
    }

    public boolean banWorkStroll() {
        return banWorkStroll;
    }

    public void setBanWorkStroll(boolean value) {
        this.banWorkStroll = value;
    }

    public int initialIdleWalkTargetInterval() {
        return initialIdleWalkTargetInterval;
    }

    public int idleWalkTargetInterval() {
        return idleWalkTargetInterval;
    }

    public void setIdleWalkTargetInterval(int value) {
        this.idleWalkTargetInterval = value;
    }

    public boolean initialIdleIntervalCoversLookTarget() {
        return initialIdleIntervalCoversLookTarget;
    }

    public boolean idleIntervalCoversLookTarget() {
        return idleIntervalCoversLookTarget;
    }

    public void setIdleIntervalCoversLookTarget(boolean value) {
        this.idleIntervalCoversLookTarget = value;
    }

    public Section global() {
        return global;
    }

    public Section section(String profession) {
        return professions.computeIfAbsent(profession, id -> new Section(null));
    }

    public List<String> professionIds() {
        return new ArrayList<>(source.professions.keySet());
    }

    public Result toConfig() {
        List<String> errors = new ArrayList<>();
        ModConfig result = ConfigManager.copyOf(source);
        result.maxFallDistance = maxFallDistance;
        result.banWorkStroll = banWorkStroll;
        result.idleWalkTargetInterval = idleWalkTargetInterval;
        result.idleIntervalCoversLookTarget = idleIntervalCoversLookTarget;
        apply(result, global, "global", errors);

        Map<String, ModConfig> output = new LinkedHashMap<>();
        for (Map.Entry<String, Section> entry : professions.entrySet()) {
            Section section = entry.getValue();
            boolean existed = section.original() != null;
            if (!existed && !section.hasEntries()) continue;
            ModConfig profession = existed ? ConfigManager.copyOf(section.original()) : new ModConfig();
            apply(profession, section, entry.getKey(), errors);
            output.put(entry.getKey(), profession);
        }
        result.professions = output;
        return new Result(result, errors);
    }

    private static void apply(ModConfig target, Section section, String label, List<String> errors) {
        target.walkOnBlockPenalties = ConfigTextFormat.toPenaltyMap(section.walkOn(), label + ".walk_on", true, errors);
        target.walkThroughBlockPenalties = ConfigTextFormat.toPenaltyMap(section.walkThrough(), label + ".walk_through", true, errors);
        target.actionsPenalties = ConfigTextFormat.toActionMap(section.actions(), label + ".actions", errors);
        target.avoids = ConfigTextFormat.toAvoidEntries(section.avoids(), label + ".avoids", errors);
    }
}
