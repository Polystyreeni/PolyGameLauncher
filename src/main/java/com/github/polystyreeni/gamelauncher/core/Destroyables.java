package com.github.polystyreeni.gamelauncher.core;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Collection of destroyables in a single object.
 */
public class Destroyables implements Destroyable {

    private final List<Destroyable> destroyables = new CopyOnWriteArrayList<>();

    public void add(Destroyable destroyable) {
        this.destroyables.add(destroyable);
    }

    @Override
    public void destroy() {
        Collections.reverse(this.destroyables);
        for (Destroyable d : this.destroyables) {
            try {
                d.destroy();
            } catch (Exception e) {
                // Continuing with the rest of destroyables
            }
        }

        this.destroyables.clear();
    }
}