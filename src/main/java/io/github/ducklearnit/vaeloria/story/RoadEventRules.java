package io.github.ducklearnit.vaeloria.story;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/** Luật chọn sự kiện ven đường: thuần Java để kiểm thử nhanh không cần mở game. */
public final class RoadEventRules {
    public record ActorSpec(String name, String title, String skin, boolean slim, float scale, String pose, String hand) {}

    public record Line(String when, String text) {}

    public record Reward(String item, int copper, int xp, int healPercent, int buffSeconds) {}

    public record EventDef(
            String id,
            String kind,
            List<String> regions,
            String when,
            int weight,
            boolean anomaly,
            ActorSpec actor,
            List<Line> lines,
            Reward reward,
            boolean fadeAfterInteract) {}

    public record Book(List<EventDef> events) {}

    private RoadEventRules() {}

    public static boolean canTrigger(
            boolean inTown,
            boolean fighting,
            boolean alreadyActive,
            long now,
            long nextAllowed,
            String region,
            List<EventDef> events) {
        if (inTown || fighting || alreadyActive || now < nextAllowed || region == null || events == null || events.isEmpty()) {
            return false;
        }
        return events.stream().anyMatch(e -> e.regions != null && e.regions.contains(region));
    }

    public static EventDef pickEvent(List<EventDef> events, String region, Predicate<String> has, double roll01) {
        if (events == null || region == null) {
            return null;
        }
        List<EventDef> pool = new ArrayList<>();
        int total = 0;
        for (EventDef def : events) {
            if (def.weight <= 0 || def.regions == null || !def.regions.contains(region)) {
                continue;
            }
            if (!Flags.holds(def.when, has)) {
                continue;
            }
            pool.add(def);
            total += def.weight;
        }
        if (pool.isEmpty() || total <= 0) {
            return null;
        }
        double target = Math.max(0, Math.min(0.999999, roll01)) * total;
        int acc = 0;
        for (EventDef def : pool) {
            acc += def.weight;
            if (target < acc) {
                return def;
            }
        }
        return pool.get(pool.size() - 1);
    }

    public static String pickLine(EventDef def, Predicate<String> has) {
        if (def == null || def.lines == null || def.lines.isEmpty()) {
            return "";
        }
        for (Line line : def.lines) {
            if (Flags.holds(line.when, has)) {
                return line.text == null ? "" : line.text;
            }
        }
        return def.lines.get(def.lines.size() - 1).text;
    }
}
