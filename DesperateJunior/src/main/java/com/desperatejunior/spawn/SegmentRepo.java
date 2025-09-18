package com.desperatejunior.spawn;

import com.desperatejunior.app.GameConfig;
import com.desperatejunior.type.EntityType;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class SegmentRepo {
    private final List<Segment> segments = new ArrayList<>();

    public SegmentRepo() {
        build();
    }

    private void build() {
        int T = GameConfig.TILE;

        // Easy segments
        segments.add(new Segment("easy_single_block", 900, 10, 4, 1)
                .p(EntityType.BLOCK, 400, 0, Map.of("height", T))
                .p(EntityType.SKILL, 500, 140, Map.of())
        );

        segments.add(new Segment("easy_spike", 900, 10, 4, 1)
                .p(EntityType.SPIKE, 520, 0, Map.of())
                .p(EntityType.SKILL, 580, 140, Map.of())
        );

        segments.add(new Segment("easy_enemy_low", 1000, 9, 5, 2)
                .p(EntityType.ENEMY, 640, 0, Map.of("amp", 36.0, "hz", 1.2))
                .p(EntityType.SKILL, 720, 120, Map.of())
        );

        // Medium segments
        segments.add(new Segment("med_block_spike_gap", 1100, 0, 8, 4)
                .p(EntityType.BLOCK, 420, 0, Map.of("height", T * 2))
                .p(EntityType.SPIKE, 760, 0, Map.of())
                .p(EntityType.SKILL, 820, 160, Map.of())
        );

        segments.add(new Segment("med_staircase", 1200, 0, 8, 4)
                .p(EntityType.BLOCK, 420, 0, Map.of("height", T))
                .p(EntityType.BLOCK, 540, 0, Map.of("height", T * 2))
                .p(EntityType.BLOCK, 660, 0, Map.of("height", T * 3))
                .p(EntityType.SKILL, 720, 240, Map.of())
        );

        segments.add(new Segment("med_two_blocks", 1100, 0, 8, 4)
                .p(EntityType.BLOCK, 450, 0, Map.of("height", T * 2))
                .p(EntityType.BLOCK, 720, 0, Map.of("height", T))
                .p(EntityType.CERTIFICATE, 880, 200, Map.of())
        );

        // Tricky segments
        segments.add(new Segment("hard_enemy_above_spike", 1200, 0, 2, 8)
                .p(EntityType.SPIKE, 560, 0, Map.of())
                .p(EntityType.ENEMY, 560, 180, Map.of("amp", 48.0, "hz", 1.4))
                .p(EntityType.CERTIFICATE, 720, 220, Map.of())
        );

        segments.add(new Segment("hard_tall_then_low", 1300, 0, 2, 8)
                .p(EntityType.BLOCK, 460, 0, Map.of("height", T * 3))
                .p(EntityType.BLOCK, 820, 0, Map.of("height", T))
                .p(EntityType.SKILL, 900, 180, Map.of())
        );

        segments.add(new Segment("hard_double_read", 1300, 0, 1, 9)
                .p(EntityType.ENEMY, 520, 140, Map.of("amp", 56.0, "hz", 1.6))
                .p(EntityType.SPIKE, 760, 0, Map.of())
                .p(EntityType.CERTIFICATE, 940, 220, Map.of())
        );

        segments.add(new Segment("med_support", 1100, 0, 5, 3)
                .p(EntityType.ENEMY, 560, 100, Map.of("amp", 40.0, "hz", 1.3))
                .p(EntityType.SUPPORT, 760, 200, Map.of())
        );
    }

    public Segment pickNext(int phase, Deque<String> lastTwo) {
        var pool = new ArrayList<Segment>();
        for (var s : segments) {
            int w = switch (phase) {
                case 0 -> s.weightPhase0;
                case 1 -> s.weightPhase1;
                default -> s.weightPhase2;
            };
            if (w <= 0) continue;
            if (lastTwo.contains(s.id)) continue; // avoid last two repeats
            for (int i = 0; i < w; i++) pool.add(s);
        }

        if (pool.isEmpty()) {
            // if filtered out everything, relax repetition rule
            for (var s : segments) {
                int w = switch (phase) {
                    case 0 -> s.weightPhase0;
                    case 1 -> s.weightPhase1;
                    default -> s.weightPhase2;
                };
                if (w <= 0) continue;
                for (int i = 0; i < w; i++) pool.add(s);
            }
        }

        return pool.get(ThreadLocalRandom.current().nextInt(pool.size()));
    }
}