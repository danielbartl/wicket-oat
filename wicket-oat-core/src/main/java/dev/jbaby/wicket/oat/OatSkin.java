package dev.jbaby.wicket.oat;

import dev.jbaby.wicket.oat.components.OatAppLayout;
import org.apache.wicket.markup.head.CssHeaderItem;
import org.apache.wicket.markup.head.HeaderItem;
import org.apache.wicket.request.resource.CssResourceReference;
import org.apache.wicket.request.resource.ResourceReference;

import java.io.Serializable;
import java.util.List;
import java.util.regex.Pattern;

/**
 * An Oat skin: the shapes - corners, control heights, type sizes, borders, shadows, the
 * focus ring and label style - keyed on a {@code data-skin} value. The skin is independent
 * of the {@link OatTheme theme} (the colours) and the {@link OatMode mode} (light or dark),
 * and every combination works.
 * <p>
 * {@link #OAT} is Oat UI's own look and the default; it adds no stylesheet. The others
 * follow shadcn/ui's styles: {@link #VEGA} its classic look, {@link #LYRA} boxy and sharp,
 * {@link #NOVA} compact, {@link #MAIA} soft and rounded, {@link #MIRA} dense, {@link #LUMA}
 * round and raised, {@link #RHEA} rounded and light, {@link #SERA} editorial and
 * {@link #SKETCH} hand-drawn. {@link #SIVA} has thick outlines and hard shadows, after the
 * HelpDesk application of Siva Prasad Reddy K.; with the default theme it brings colours of
 * its own.
 * <p>
 * The current user's skin is read with {@link #current()} and changed with
 * {@link #setCurrent(OatSkin)}; it is kept by {@link OatSettings#getSkinStore()}. A skin
 * is for the whole page: put it on the {@code <html>} tag, as {@code OatHtml} does.
 *
 * @param value the {@code data-skin} value: lowercase letters, digits and dashes
 * @param label a human-readable name
 * @param stylesheet the skin's stylesheet, added to every page that uses the skin, or
 *                   {@code null} for Oat's own look
 */
public record OatSkin(String value, String label, ResourceReference stylesheet) implements Serializable {

    private static final Pattern VALUE = Pattern.compile("[a-z0-9-]+");

    /**
     * The rules every skin but {@link #OAT} shares, reading the {@code --skin-*} variables
     * each skin sets. A skin of your own can depend on it, as the built-in ones do.
     */
    public static final CssResourceReference SKIN_CSS = new CssResourceReference(OatAppLayout.class, "skins/skin.css");

    /** Oat UI's own look; the default. */
    public static final OatSkin OAT = new OatSkin("oat", "Oat", null);
    /** shadcn/ui's classic look: medium corners and 36px controls. */
    public static final OatSkin VEGA = builtIn("vega", "Vega");
    /** Boxy and sharp: square corners, small type and a thin focus ring. */
    public static final OatSkin LYRA = builtIn("lyra", "Lyra");
    /** Compact: 32px controls and tighter cards. */
    public static final OatSkin NOVA = builtIn("nova", "Nova");
    /** Soft and rounded: pill buttons and fields on a light fill. */
    public static final OatSkin MAIA = builtIn("maia", "Maia");
    /** Dense: 28px controls and small type, for screens full of data. */
    public static final OatSkin MIRA = builtIn("mira", "Mira");
    /** Round and raised: pill buttons, borderless fields and a deeper shadow. */
    public static final OatSkin LUMA = builtIn("luma", "Luma");
    /** Rounded and light: borderless fields and round cards. */
    public static final OatSkin RHEA = builtIn("rhea", "Rhea");
    /** Editorial: square corners, spaced capitals and underlined fields. */
    public static final OatSkin SERA = builtIn("sera", "Sera");
    /** Hand-drawn, for mockups: pencil lines, uneven corners and a handwritten font. */
    public static final OatSkin SKETCH = builtIn("sketch", "Sketch");
    /**
     * Thick outlines, hard shadows and yellow highlights. With {@link OatTheme#DEFAULT} it
     * brings its own colours, such as its blue sidebar, and font; any other theme keeps its own.
     */
    public static final OatSkin SIVA = builtIn("siva", "Siva");

    private static final List<OatSkin> BUILT_INS = List.of(OAT, VEGA, LYRA, NOVA, MAIA, MIRA, LUMA, RHEA, SERA, SKETCH, SIVA);

    public OatSkin {
        if (value == null || !VALUE.matcher(value).matches()) {
            throw new IllegalArgumentException("A skin value must be lowercase letters, digits and dashes, but was " + value);
        }
        if (label == null) {
            label = value;
        }
    }

    private static OatSkin builtIn(String value, String label) {
        return new OatSkin(value, label, skinStylesheet(OatAppLayout.class, "skins/" + value + ".css"));
    }

    /**
     * A skin stylesheet that comes after {@link #SKIN_CSS}, so it can set the
     * {@code --skin-*} variables those rules read, and override them.
     */
    public static CssResourceReference skinStylesheet(Class<?> scope, String name) {
        return new CssResourceReference(scope, name) {
            @Override
            public List<HeaderItem> getDependencies() {
                return List.of(CssHeaderItem.forReference(SKIN_CSS));
            }
        };
    }

    /** The skins Oat ships with, in the order {@code OatSkinSwitcher} shows them. */
    public static List<OatSkin> builtIns() {
        return BUILT_INS;
    }

    /**
     * The current user's skin: the stored choice if it is a registered skin, otherwise the
     * configured default.
     */
    public static OatSkin current() {
        OatSettings settings = OatSettings.get();
        OatSkin stored = settings.findSkin(settings.getSkinStore().load());
        return stored != null ? stored : settings.getDefaultSkin();
    }

    /** Stores the current user's skin; {@code null} goes back to the default. */
    public static void setCurrent(OatSkin skin) {
        OatSettings.get().getSkinStore().save(skin == null ? null : skin.value());
    }
}
