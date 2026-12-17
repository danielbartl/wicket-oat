package dev.jbaby.wicket.oat;

import org.apache.wicket.Application;
import org.apache.wicket.MetaDataKey;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Application-wide Wicket Oat settings, returned by {@link WicketOats#install}:
 *
 * <pre>
 * WicketOats.install(this)
 *         .setDefaultTheme(OatTheme.HARBOR)
 *         .setDefaultMode(OatMode.LIGHT)
 *         .setDefaultSkin(OatSkin.VEGA)
 *         .addTheme(new OatTheme("brand", "Brand"));
 * </pre>
 */
public class OatSettings implements Serializable {

    private static final MetaDataKey<OatSettings> KEY = new MetaDataKey<>() {};

    private OatTheme defaultTheme = OatTheme.DEFAULT;
    private final List<OatTheme> themes = new ArrayList<>(OatTheme.builtIns());
    private OatPreferenceStore themeStore = new CookiePreferenceStore("oat-theme");
    private OatMode defaultMode = OatMode.SYSTEM;
    private OatPreferenceStore modeStore = new CookiePreferenceStore("oat-mode");
    private OatSkin defaultSkin = OatSkin.OAT;
    private final List<OatSkin> skins = new ArrayList<>(OatSkin.builtIns());
    private OatPreferenceStore skinStore = new CookiePreferenceStore("oat-skin");
    private OatDensity density = OatDensity.DEFAULT;
    private boolean addResources = true;
    private boolean accessibilityChecks;

    /** The settings of the current application. */
    public static OatSettings get() {
        return get(Application.get());
    }

    public static synchronized OatSettings get(Application application) {
        OatSettings settings = application.getMetaData(KEY);
        if (settings == null) {
            settings = new OatSettings();
            settings.accessibilityChecks = application.usesDevelopmentConfig();
            application.setMetaData(KEY, settings);
        }
        return settings;
    }

    public OatTheme getDefaultTheme() {
        return defaultTheme;
    }

    /** The theme for users who haven't chosen one; {@link OatTheme#DEFAULT} by default. */
    public OatSettings setDefaultTheme(OatTheme defaultTheme) {
        this.defaultTheme = Objects.requireNonNull(defaultTheme);
        return this;
    }

    /** The themes users can choose from, e.g. in {@code OatThemeSwitcher}. */
    public List<OatTheme> getThemes() {
        return Collections.unmodifiableList(themes);
    }

    /** Makes a theme of your own selectable; one with the same value is replaced. */
    public OatSettings addTheme(OatTheme theme) {
        themes.removeIf(t -> t.value().equals(theme.value()));
        themes.add(Objects.requireNonNull(theme));
        return this;
    }

    /** Replaces the selectable themes, e.g. to offer only your own. */
    public OatSettings setThemes(List<OatTheme> themes) {
        this.themes.clear();
        this.themes.addAll(themes);
        return this;
    }

    /** The selectable theme with the given {@code data-theme} value, or {@code null}. */
    public OatTheme findTheme(String value) {
        return value == null ? null : themes.stream().filter(t -> t.value().equals(value)).findFirst().orElse(null);
    }

    public OatSkin getDefaultSkin() {
        return defaultSkin;
    }

    /** The skin for users who haven't chosen one; {@link OatSkin#OAT}, Oat's own look, by default. */
    public OatSettings setDefaultSkin(OatSkin defaultSkin) {
        this.defaultSkin = Objects.requireNonNull(defaultSkin);
        return this;
    }

    public List<OatSkin> getSkins() {
        return Collections.unmodifiableList(skins);
    }

    /** Makes a skin of your own selectable; one with the same value is replaced. */
    public OatSettings addSkin(OatSkin skin) {
        skins.removeIf(s -> s.value().equals(skin.value()));
        skins.add(Objects.requireNonNull(skin));
        return this;
    }

    /** Replaces the selectable skins, e.g. to offer only a few. */
    public OatSettings setSkins(List<OatSkin> skins) {
        this.skins.clear();
        this.skins.addAll(skins);
        return this;
    }

    /** The selectable skin with the given {@code data-skin} value, or {@code null}. */
    public OatSkin findSkin(String value) {
        return value == null ? null : skins.stream().filter(s -> s.value().equals(value)).findFirst().orElse(null);
    }

    public OatMode getDefaultMode() {
        return defaultMode;
    }

    /**
     * The mode for users who haven't chosen one: {@link OatMode#SYSTEM} by default, which
     * follows the operating system's light or dark appearance.
     */
    public OatSettings setDefaultMode(OatMode defaultMode) {
        this.defaultMode = Objects.requireNonNull(defaultMode);
        return this;
    }

    public OatDensity getDensity() {
        return density;
    }

    /**
     * How tightly components are laid out, for every user and theme; {@code DEFAULT} by
     * default. {@code COMPACT} suits data-heavy apps with many forms and tables.
     */
    public OatSettings setDensity(OatDensity density) {
        this.density = Objects.requireNonNull(density);
        return this;
    }

    public boolean isAddResources() {
        return addResources;
    }

    /**
     * Whether Oat's CSS and JS are added to every page (the default). Turn it off to add
     * them yourself with {@link WicketOats#renderResources} only where Oat is used. A
     * theme's or a skin's stylesheet is then added on its own, and Oat's CSS must come
     * before it in the page's head.
     */
    public OatSettings setAddResources(boolean addResources) {
        this.addResources = addResources;
        return this;
    }

    public boolean isAccessibilityChecks() {
        return accessibilityChecks;
    }

    /**
     * Whether a page with an accessibility mistake that Oat can detect fails to render, with
     * a message saying how to fix it. For now that is a button without an accessible name,
     * such as an icon-only button without an {@code aria-label}. On in Wicket's development
     * mode, so that tests and local runs catch the mistake; off in deployment.
     */
    public OatSettings setAccessibilityChecks(boolean accessibilityChecks) {
        this.accessibilityChecks = accessibilityChecks;
        return this;
    }

    public OatPreferenceStore getThemeStore() {
        return themeStore;
    }

    /**
     * Where each user's theme is kept: an {@code oat-theme} cookie, cached in the session,
     * by default ({@link CookiePreferenceStore}); {@link SessionPreferenceStore} for the
     * session only, or your own, e.g. backed by a user profile.
     */
    public OatSettings setThemeStore(OatPreferenceStore themeStore) {
        this.themeStore = Objects.requireNonNull(themeStore);
        return this;
    }

    public OatPreferenceStore getModeStore() {
        return modeStore;
    }

    /** Where each user's mode is kept: an {@code oat-mode} cookie by default, as for the theme. */
    public OatSettings setModeStore(OatPreferenceStore modeStore) {
        this.modeStore = Objects.requireNonNull(modeStore);
        return this;
    }

    public OatPreferenceStore getSkinStore() {
        return skinStore;
    }

    /** Where each user's skin is kept: an {@code oat-skin} cookie by default, as for the theme. */
    public OatSettings setSkinStore(OatPreferenceStore skinStore) {
        this.skinStore = Objects.requireNonNull(skinStore);
        return this;
    }
}
