package dev.jbaby.wicket.oat;

/**
 * Light, dark or the system's appearance: the {@code data-mode} value on {@code <html>},
 * which sets the page's {@code color-scheme}. Every theme has light and dark colours, so
 * the mode is independent of the theme and the skin:
 *
 * <pre>
 * WicketOats.install(this).setDefaultMode(OatMode.DARK);
 * </pre>
 *
 * The current user's mode is read with {@link #current()} and changed with
 * {@link #setCurrent(OatMode)}; it is kept by {@link OatSettings#getModeStore()}, a cookie
 * by default. {@link #SYSTEM} follows the operating system's setting, also when it changes,
 * with no script.
 */
public enum OatMode {

    LIGHT("light", "☀️"),
    DARK("dark", "🌙"),
    /** The operating system's light or dark appearance; the default. */
    SYSTEM("system", "💻");

    private final String value;
    private final String icon;

    OatMode(String value, String icon) {
        this.value = value;
        this.icon = icon;
    }

    /** The {@code data-mode} value: {@code light}, {@code dark} or {@code system}. */
    public String value() {
        return value;
    }

    /** A short symbol for mode pickers, such as {@code OatModeSwitcher}. */
    public String icon() {
        return icon;
    }

    /** The mode with the given {@code data-mode} value, or {@code null}. */
    public static OatMode fromValue(String value) {
        for (OatMode mode : values()) {
            if (mode.value.equals(value)) {
                return mode;
            }
        }
        return null;
    }

    /** The current user's mode: the stored choice, otherwise the configured default. */
    public static OatMode current() {
        OatSettings settings = OatSettings.get();
        OatMode stored = fromValue(settings.getModeStore().load());
        return stored != null ? stored : settings.getDefaultMode();
    }

    /** Stores the current user's mode; {@code null} goes back to the default. */
    public static void setCurrent(OatMode mode) {
        OatSettings.get().getModeStore().save(mode == null ? null : mode.value);
    }
}
