package dev.jbaby.wicket.oat;

import dev.jbaby.wicket.oat.components.OatAppLayout;
import org.apache.wicket.request.resource.CssResourceReference;
import org.apache.wicket.request.resource.ResourceReference;

import java.io.Serializable;
import java.util.List;
import java.util.regex.Pattern;

/**
 * An Oat theme: the colours and the font, in light and dark, keyed on a {@code data-theme}
 * value. The theme is independent of the {@link OatMode mode} (light, dark or the
 * system's) and the {@link OatSkin skin} (the shapes), and every combination works.
 * <p>
 * A theme's stylesheet sets Oat's colour variables for its {@code data-theme} value, each
 * with its light and dark colour in {@code light-dark()}, so it follows the mode:
 *
 * <pre>
 * [data-theme="brand"] {
 *     --primary: light-dark(#1d4ed8, #93c5fd);
 *     --primary-foreground: light-dark(#fff, #172554);
 * }
 * </pre>
 *
 * Register it with the stylesheet, which Oat then adds to the pages that use the theme,
 * or without one when the rules are in a stylesheet of your own on every page:
 *
 * <pre>
 * WicketOats.install(this).addTheme(new OatTheme("brand", "Brand", null,
 *         new CssResourceReference(App.class, "brand.css")));
 * </pre>
 *
 * The current user's theme is read with {@link #current()} and changed with
 * {@link #setCurrent(OatTheme)}; it is kept by {@link OatSettings#getThemeStore()}.
 *
 * @param value the {@code data-theme} value: lowercase letters, digits and dashes
 * @param label a human-readable name
 * @param icon a short symbol (e.g. an emoji) shown by {@code OatThemeSwitcher}, or {@code null} to show the label
 * @param stylesheet the theme's stylesheet, added to every page that uses the theme, or
 *                   {@code null} if its rules are in a stylesheet the pages have anyway
 */
public record OatTheme(String value, String label, String icon, ResourceReference stylesheet) implements Serializable {

    private static final Pattern VALUE = Pattern.compile("[a-z0-9-]+");

    /** Oat's own neutral colours and its system font. */
    public static final OatTheme DEFAULT = new OatTheme("default", "Default", "⚪");
    /** Navy and slate, with rounder corners. */
    public static final OatTheme HARBOR = builtIn("harbor", "Harbor", "⚓");
    /** Warm paper, ink-brown text and a serif font from the visitor's system; suits the Sera skin. */
    public static final OatTheme PAPER = builtIn("paper", "Paper", "📜");
    /** A monospace font, a green accent, capital labels, square badges and framed cards. */
    public static final OatTheme CONSOLE = builtIn("console", "Console", "⌨️");

    private static final List<OatTheme> BUILT_INS = List.of(DEFAULT, HARBOR, PAPER, CONSOLE);

    public OatTheme {
        if (value == null || !VALUE.matcher(value).matches()) {
            throw new IllegalArgumentException("A theme value must be lowercase letters, digits and dashes, but was " + value);
        }
        if (label == null) {
            label = value;
        }
    }

    /** A theme whose rules are in a stylesheet the pages have anyway. */
    public OatTheme(String value, String label, String icon) {
        this(value, label, icon, null);
    }

    /** A theme without an icon, whose rules are in a stylesheet the pages have anyway; theme pickers show its label. */
    public OatTheme(String value, String label) {
        this(value, label, null, null);
    }

    private static OatTheme builtIn(String value, String label, String icon) {
        return new OatTheme(value, label, icon, new CssResourceReference(OatAppLayout.class, "themes/" + value + ".css"));
    }

    /** The themes Oat ships with, in the order {@code OatThemeSwitcher} shows them. */
    public static List<OatTheme> builtIns() {
        return BUILT_INS;
    }

    /** The {@code data-theme} value; same as {@link #value()}. */
    public String getValue() {
        return value;
    }

    /**
     * The current user's theme: the stored choice if it is a registered theme, otherwise
     * the configured default.
     */
    public static OatTheme current() {
        OatSettings settings = OatSettings.get();
        OatTheme stored = settings.findTheme(settings.getThemeStore().load());
        return stored != null ? stored : settings.getDefaultTheme();
    }

    /** Stores the current user's theme; {@code null} goes back to the default. */
    public static void setCurrent(OatTheme theme) {
        OatSettings.get().getThemeStore().save(theme == null ? null : theme.value());
    }
}
