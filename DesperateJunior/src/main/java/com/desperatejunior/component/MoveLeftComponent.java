package com.desperatejunior.component;

import com.almasb.fxgl.entity.component.Component;
import javafx.beans.property.DoubleProperty;

/**

 Scrolls entity left using shared speed * multiplier (for parallax).
 */
public class MoveLeftComponent extends Component {

    private final DoubleProperty speed;
    private final double multiplier;

    public MoveLeftComponent(DoubleProperty sharedSpeed, double multiplier) {
        this.speed = sharedSpeed;
        this.multiplier = multiplier;
    }

    @Override
    public void onUpdate(double tpf) {
        entity.translateX(-(speed.get() * multiplier) * tpf);
    }

}