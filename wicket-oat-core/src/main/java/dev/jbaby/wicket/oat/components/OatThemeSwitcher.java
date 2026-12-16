package dev.jbaby.wicket.oat.components;

import dev.jbaby.wicket.oat.OatSettings;
import dev.jbaby.wicket.oat.OatTheme;

import java.util.List;

/**
 * Links to switch between the themes registered in {@link OatSettings} - the built-in
 * ones plus any added with {@link OatSettings#addTheme}. Each link shows the theme's
 * icon (or its label if it has none); the current theme is marked
 * {@code aria-current="true"}. The links are stateless, so the switcher can sit on a
 * stateless page, e.g. a sign-in page, without making it stateful. {@link OatModeSwitcher}
 * switches between light and dark.
 */
public class OatThemeSwitcher extends AppearanceSwitcher<OatTheme> {

    public OatThemeSwitcher(String id) {
        super(id);
    }

    @Override
    List<OatTheme> choices() {
        return List.copyOf(OatSettings.get().getThemes());
    }

    @Override
    String name(OatTheme theme) {
        return theme.label();
    }

    @Override
    String icon(OatTheme theme) {
        return theme.icon();
    }

    @Override
    boolean isCurrent(OatTheme theme) {
        return theme.equals(OatTheme.current());
    }

    @Override
    void select(OatTheme theme) {
        OatTheme.setCurrent(theme);
    }
}
