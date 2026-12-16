package dev.jbaby.wicket.oat.behaviors;

import dev.jbaby.wicket.oat.OatMode;
import org.apache.wicket.Component;
import org.apache.wicket.behavior.Behavior;
import org.apache.wicket.markup.ComponentTag;

/**
 * Sets the {@code data-mode} attribute - light, dark or the system's - that Oat's colours
 * follow. Without a mode it applies the current user's mode ({@link OatMode#current()}) -
 * put it on the {@code <html>} tag, as {@code OatHtml} does. With a mode it pins a
 * component to it, e.g. a light card on a dark page; the component keeps the page's theme.
 */
public class OatModeBehavior extends Behavior {

    private final OatMode mode;

    /** Applies the current user's mode. */
    public OatModeBehavior() {
        this(null);
    }

    /** Applies the given mode, or the current user's mode if {@code null}. */
    public OatModeBehavior(OatMode mode) {
        this.mode = mode;
    }

    @Override
    public void onComponentTag(Component component, ComponentTag tag) {
        super.onComponentTag(component, tag);
        tag.put("data-mode", (mode != null ? mode : OatMode.current()).value());
    }
}
