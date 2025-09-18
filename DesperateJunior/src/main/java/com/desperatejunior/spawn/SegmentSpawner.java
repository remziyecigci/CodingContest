package com.desperatejunior.spawn;

import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.entity.Entity;
import com.almasb.fxgl.entity.SpawnData;
import com.almasb.fxgl.entity.component.Component;
import com.desperatejunior.app.GameConfig;
import com.desperatejunior.type.EntityType;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

public class SegmentSpawner extends Component {
    private final SegmentRepo repo = new SegmentRepo();
    private final Deque<String> lastTwo = new ArrayDeque<>(2);

    // NEW: Define the array of possible collectible types for random selection.
    private static final String[] COLLECTIBLE_TYPES = {"SKILL", "CERTIFICATE", "SUPPORT"};

    @Override
    public void onAdded() {
        ensureAheadContent();
    }

    @Override
    public void onUpdate(double tpf) {
        ensureAheadContent();
    }

    private void ensureAheadContent() {
        double frontier = computeCurrentFrontierX();
        double target = GameConfig.WIDTH + 1800;

        while (frontier < target) {
            var seg = repo.pickNext(FXGL.geti("phase"), lastTwo);
            int startX = (int) Math.max(frontier + 64, GameConfig.WIDTH + 200);

            spawnSegment(seg, startX);

            frontier = startX + seg.width;

            if (lastTwo.size() == 2) lastTwo.removeFirst();
            lastTwo.addLast(seg.id);
        }
    }

    private double computeCurrentFrontierX() {
        List<Entity> es = FXGL.getGameWorld().getEntitiesByType(
                EntityType.BLOCK, EntityType.SPIKE, EntityType.ENEMY,
                EntityType.SKILL, EntityType.CERTIFICATE, EntityType.SUPPORT
        );
        return es.stream().mapToDouble(e -> e.getX() + e.getWidth()).max().orElse(0);
    }

    private void spawnSegment(Segment seg, int startX) {
        int groundY = GameConfig.GROUND_Y;
        int T = GameConfig.TILE;

        for (var p : seg.placements) {
            // Note: The original 'name' variable is no longer needed for collectibles.
            switch (p.type) {
                case BLOCK -> {
                    int h = (int) p.meta.getOrDefault("height", T);
                    FXGL.spawn("BLOCK", new SpawnData(startX + p.x, groundY - h).put("height", h));
                }
                case SPIKE -> FXGL.spawn("SPIKE", startX + p.x, groundY - T);
                case ENEMY -> {
                    int yOffset = p.y;
                    double amp = ((Number) p.meta.getOrDefault("amp", 48.0)).doubleValue();
                    double hz = ((Number) p.meta.getOrDefault("hz", 1.2)).doubleValue();
                    FXGL.spawn("ENEMY", new SpawnData(startX + p.x, groundY - 64 - yOffset).put("amp", amp).put("hz", hz));
                }
                // MODIFIED: This entire case now handles the randomization logic.
                case SKILL, CERTIFICATE, SUPPORT -> {
                    // Randomly pick one of the three collectible types from our array.
                    String randomCollectible = COLLECTIBLE_TYPES[FXGL.random(0, 2)];

                    int yOffset = p.y == 0 ? 140 : p.y;
                    // Spawn the randomly chosen collectible instead of the one defined in the segment file.
                    FXGL.spawn(randomCollectible, startX + p.x, groundY - 64 - yOffset);
                }
                default -> {
                }
            }
        }
    }
}