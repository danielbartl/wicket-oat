package dev.jbaby.wicket.oat;

import org.apache.wicket.util.cookies.CookieDefaults;
import org.apache.wicket.util.cookies.CookieUtils;

import java.time.Duration;

/**
 * Keeps a choice in a cookie, so it survives the session, and caches it in the session.
 * The default store for the theme ({@code oat-theme}), the mode ({@code oat-mode}) and the
 * skin ({@code oat-skin}).
 */
public class CookiePreferenceStore extends SessionPreferenceStore {

    private final String cookieName;
    private final Duration maxAge;

    /** A cookie with the given name, kept for a year. */
    public CookiePreferenceStore(String cookieName) {
        this(cookieName, Duration.ofDays(365));
    }

    public CookiePreferenceStore(String cookieName, Duration maxAge) {
        super(cookieName);
        this.cookieName = cookieName;
        this.maxAge = maxAge;
    }

    @Override
    public String load() {
        String value = super.load();
        return value != null ? value : cookies().load(cookieName);
    }

    @Override
    public void save(String value) {
        super.save(value);
        if (value == null) {
            cookies().remove(cookieName);
        } else {
            cookies().save(cookieName, value);
        }
    }

    private CookieUtils cookies() {
        CookieDefaults defaults = new CookieDefaults();
        defaults.setMaxAge((int) maxAge.toSeconds());
        defaults.setHttpOnly(true);
        defaults.setSameSite(CookieDefaults.SameSite.Lax);
        return new CookieUtils(defaults);
    }
}
