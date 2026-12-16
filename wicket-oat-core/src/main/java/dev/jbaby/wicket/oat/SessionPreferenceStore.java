package dev.jbaby.wicket.oat;

import org.apache.wicket.MetaDataKey;
import org.apache.wicket.Session;

import java.util.HashMap;
import java.util.Objects;

/**
 * Keeps a choice in the Wicket session's metadata, under its name, so it works with any
 * session class and lasts as long as the session.
 */
public class SessionPreferenceStore implements OatPreferenceStore {

    private static final MetaDataKey<HashMap<String, String>> KEY = new MetaDataKey<>() {};

    private final String name;

    /** @param name what the choice is kept under, e.g. {@code oat-theme}; one name per store */
    public SessionPreferenceStore(String name) {
        this.name = Objects.requireNonNull(name);
    }

    @Override
    public String load() {
        if (!Session.exists()) {
            return null;
        }
        HashMap<String, String> values = Session.get().getMetaData(KEY);
        return values == null ? null : values.get(name);
    }

    @Override
    public void save(String value) {
        Session session = Session.get();
        HashMap<String, String> values = session.getMetaData(KEY);
        // A copy, so a session that was serialized and read back gets the change too
        values = values == null ? new HashMap<>() : new HashMap<>(values);
        if (value == null) {
            values.remove(name);
        } else {
            values.put(name, value);
        }
        session.setMetaData(KEY, values);
        if (session.isTemporary()) {
            session.bind();
        }
    }
}
