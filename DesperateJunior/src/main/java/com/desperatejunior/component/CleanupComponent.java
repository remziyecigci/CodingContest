package com.desperatejunior.component;

import com.almasb.fxgl.entity.component.Component;

public class CleanupComponent extends Component {
    @Override
    public void onUpdate(double tpf) {
        if (entity.getX() + entity.getWidth() < -200) {
            entity.removeFromWorld();
        }
    }
}