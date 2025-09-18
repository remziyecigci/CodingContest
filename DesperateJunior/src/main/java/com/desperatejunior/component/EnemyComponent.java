package com.desperatejunior.component;

import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.entity.component.Component;

/**

 Simple horizontal sine motion on top of MoveLeft scroll.

 Difficulty scales frequency slightly by phase.
 */
public class EnemyComponent extends Component {

    private double t = 0.0;
    private double baseX;
    private double amplitude;
    private double baseY;
    private double baseFreqHz;

    public EnemyComponent(double amplitude, double freqHz) {
        this.amplitude = amplitude;
        this.baseFreqHz = freqHz;
    }

    @Override
    public void onAdded() {
        baseX = entity.getX();
        baseY = entity.getY();
    }

    @Override
    public void onUpdate(double tpf) {
        t += tpf;
        int phase = FXGL.geti("phase");
        double freq = switch (phase) {
            case 0 -> baseFreqHz;
            case 1 -> baseFreqHz * 1.2;
            default -> baseFreqHz * 1.4;
        };

        // oscillate x around the scrolling position
        double offset = amplitude * Math.sin(2 * Math.PI * freq * t);

        // We offset relative to the original "baseX" so motion persists while MoveLeft scrolls independently
        // To keep the sine centered around the entity's current scrolled position, just translate by offset each frame.
        // The simplest approach: setX(baseX + offset); but baseX is only correct at start.
        // Better: apply local offset: translateX by difference between new offset and previous offset.
        // For jam simplicity, we just set local x based on base and elapsed.
        // Combine with MoveLeft: the MoveLeft component will already move left; so we only add the oscillation around base.
        entity.setX(entity.getX() + (offset - lastOffset));
        lastOffset = offset;

        // slight vertical bob optional: comment out if too busy
        // entity.setY(baseY + 2 * Math.sin(2 * Math.PI * freq * t * 0.5));
    }
    private double lastOffset = 0.0;

}