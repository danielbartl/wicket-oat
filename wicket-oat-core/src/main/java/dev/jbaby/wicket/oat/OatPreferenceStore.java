package dev.jbaby.wicket.oat;

import java.io.Serializable;

/**
 * Keeps one of the current user's appearance choices - their theme, mode or skin - as the
 * value of its {@code data-*} attribute.
 *
 * @see OatSettings#setThemeStore(OatPreferenceStore)
 * @see OatSettings#setModeStore(OatPreferenceStore)
 * @see OatSettings#setSkinStore(OatPreferenceStore)
 */
public interface OatPreferenceStore extends Serializable {

    /** The stored value for the current user, or {@code null} if none. */
    String load();

    /** Stores the current user's value; {@code null} clears it. */
    void save(String value);
}
