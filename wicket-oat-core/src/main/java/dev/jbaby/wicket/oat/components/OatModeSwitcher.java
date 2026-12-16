package dev.jbaby.wicket.oat.components;

import dev.jbaby.wicket.oat.OatMode;

import java.util.List;

/**
 * Links to switch between light, dark and the system's mode, which every theme follows.
 * Each link shows the mode's icon and is named by its label, from the
 * {@code OatModeSwitcher.light}, {@code .dark} and {@code .system} resources; the current
 * mode is marked {@code aria-current="true"}. The links are stateless, so the switcher can
 * sit on a stateless page without making it stateful.
 */
public class OatModeSwitcher extends AppearanceSwitcher<OatMode> {

    public OatModeSwitcher(String id) {
        super(id);
    }

    @Override
    List<OatMode> choices() {
        return List.of(OatMode.values());
    }

    @Override
    String name(OatMode mode) {
        return getString("OatModeSwitcher." + mode.value());
    }

    @Override
    String icon(OatMode mode) {
        return mode.icon();
    }

    @Override
    boolean isCurrent(OatMode mode) {
        return mode == OatMode.current();
    }

    @Override
    void select(OatMode mode) {
        OatMode.setCurrent(mode);
    }
}
