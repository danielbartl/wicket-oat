package dev.jbaby.wicket.oat.components;

import dev.jbaby.wicket.oat.OatSettings;
import dev.jbaby.wicket.oat.OatSkin;

import java.util.List;

/**
 * Links to switch between the skins registered in {@link OatSettings}, each showing the
 * skin's name; the current skin is marked {@code aria-current="true"}. The links are
 * stateless, so the switcher can sit on a stateless page without making it stateful.
 */
public class OatSkinSwitcher extends AppearanceSwitcher<OatSkin> {

    public OatSkinSwitcher(String id) {
        super(id);
    }

    @Override
    List<OatSkin> choices() {
        return List.copyOf(OatSettings.get().getSkins());
    }

    @Override
    String name(OatSkin skin) {
        return skin.label();
    }

    @Override
    String icon(OatSkin skin) {
        return null;
    }

    @Override
    boolean isCurrent(OatSkin skin) {
        return skin.equals(OatSkin.current());
    }

    @Override
    void select(OatSkin skin) {
        OatSkin.setCurrent(skin);
    }
}
