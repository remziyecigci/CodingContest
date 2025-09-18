package com.desperatejunior.spawn;

import com.desperatejunior.type.EntityType;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Segment {
    public static class Placement {
        public final EntityType type;
        public final int x; // local x from segment start
        public final int y; // local y (for some types relative to ground handled by spawner)
        public final Map<String, Object> meta;

        public Placement(EntityType type, int x, int y, Map<String, Object> meta) {
            this.type = type;
            this.x = x;
            this.y = y;
            this.meta = meta;
        }
    }

    public final String id;
    public final int width;
    public final int weightPhase0;
    public final int weightPhase1;
    public final int weightPhase2;
    public final List<Placement> placements = new ArrayList<>();

    public Segment(String id, int width, int w0, int w1, int w2) {
        this.id = id;
        this.width = width;
        this.weightPhase0 = w0;
        this.weightPhase1 = w1;
        this.weightPhase2 = w2;
    }

    public Segment p(EntityType type, int x, int y, Map<String, Object> meta) {
        placements.add(new Placement(type, x, y, meta));
        return this;
    }
}