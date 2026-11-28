package joshie.vbc.client;

import joshie.vbc.config.AvoidEntry;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.regex.Pattern;

public final class ConfigTextFormat {
    private static final Pattern ID = Pattern.compile("^[a-z0-9_.-]+:[a-z0-9_./-]+$");
    private static final Pattern TAG = Pattern.compile("^#[a-z0-9_.-]+:[a-z0-9_./-]+$");
    private static final Comparator<String> KEY_ORDER = (a, b) -> {
        boolean aDefault = a.equals("default");
        boolean bDefault = b.equals("default");
        if (aDefault != bDefault) return aDefault ? 1 : -1;
        boolean aTag = a.startsWith("#");
        boolean bTag = b.startsWith("#");
        if (aTag != bTag) return aTag ? -1 : 1;
        return a.compareTo(b);
    };
    private static final Comparator<AvoidEntry> AVOID_ORDER = (a, b) -> {
        int byBlock = a.block.compareTo(b.block);
        if (byBlock != 0) return byBlock;
        int byRadius = Integer.compare(a.radius, b.radius);
        if (byRadius != 0) return byRadius;
        return Double.compare(a.penalty, b.penalty);
    };

    private ConfigTextFormat() {
    }

    public static List<PenaltyDraft> toPenaltyDrafts(Map<String, Double> penalties) {
        List<String> keys = new ArrayList<>(penalties.keySet());
        keys.sort(KEY_ORDER);
        List<PenaltyDraft> entries = new ArrayList<>(keys.size());
        for (String key : keys) {
            Double value = penalties.get(key);
            if (value != null) {
                entries.add(new PenaltyDraft(key, Double.toString(value)));
            }
        }
        return entries;
    }

    public static List<AvoidDraft> toAvoidDrafts(List<AvoidEntry> avoids) {
        List<AvoidEntry> sorted = new ArrayList<>(avoids);
        sorted.sort(AVOID_ORDER);
        List<AvoidDraft> entries = new ArrayList<>(sorted.size());
        for (AvoidEntry avoid : sorted) {
            entries.add(new AvoidDraft(avoid.block, Integer.toString(avoid.radius), Double.toString(avoid.penalty)));
        }
        return entries;
    }

    public static Map<String, Double> toPenaltyMap(List<PenaltyDraft> entries, String label, boolean allowDefault, List<String> errors) {
        return parsePenaltyEntries(entries, label, key -> isValidKey(key, allowDefault), errors);
    }

    public static Map<String, Double> toActionMap(List<PenaltyDraft> entries, String label, List<String> errors) {
        return parsePenaltyEntries(entries, label, key -> !key.isEmpty(), errors);
    }

    public static List<AvoidEntry> toAvoidEntries(List<AvoidDraft> entries, String label, List<String> errors) {
        List<AvoidEntry> result = new ArrayList<>();
        for (int i = 0; i < entries.size(); i++) {
            AvoidDraft entry = entries.get(i);
            String block = entry.block().trim();
            if (!isValidKey(block, false)) {
                errors.add(label + " row " + (i + 1) + ": invalid block " + block);
                continue;
            }
            try {
                int radius = Integer.parseInt(entry.radius().trim());
                if (radius < 0) {
                    errors.add(label + " row " + (i + 1) + ": radius must be non negative");
                    continue;
                }
                double penalty = Double.parseDouble(entry.penalty().trim());
                if (!Double.isFinite(penalty)) {
                    errors.add(label + " row " + (i + 1) + ": penalty must be finite");
                    continue;
                }
                result.add(new AvoidEntry(block, radius, penalty));
            } catch (NumberFormatException e) {
                errors.add(label + " row " + (i + 1) + ": invalid radius or penalty");
            }
        }
        result.sort(AVOID_ORDER);
        return result;
    }

    private static Map<String, Double> parsePenaltyEntries(List<PenaltyDraft> entries, String label, Predicate<String> keyCheck, List<String> errors) {
        Map<String, Double> result = new LinkedHashMap<>();
        for (int i = 0; i < entries.size(); i++) {
            PenaltyDraft entry = entries.get(i);
            String key = entry.key().trim();
            String valueText = entry.value().trim();
            if (!keyCheck.test(key)) {
                errors.add(label + " row " + (i + 1) + ": invalid key " + key);
                continue;
            }
            if (result.containsKey(key)) {
                errors.add(label + " row " + (i + 1) + ": duplicate key " + key);
                continue;
            }
            try {
                double value = Double.parseDouble(valueText);
                if (!Double.isFinite(value)) {
                    errors.add(label + " row " + (i + 1) + ": value must be finite");
                    continue;
                }
                result.put(key, value);
            } catch (NumberFormatException e) {
                errors.add(label + " row " + (i + 1) + ": invalid number " + valueText);
            }
        }
        return sortWalkMap(result);
    }

    private static Map<String, Double> sortWalkMap(Map<String, Double> input) {
        List<String> keys = new ArrayList<>(input.keySet());
        keys.sort(KEY_ORDER);
        Map<String, Double> sorted = new LinkedHashMap<>();
        for (String key : keys) {
            sorted.put(key, input.get(key));
        }
        return sorted;
    }

    private static boolean isValidKey(String key, boolean allowDefault) {
        if (allowDefault && key.equals("default")) return true;
        return ID.matcher(key).matches() || TAG.matcher(key).matches();
    }
}
