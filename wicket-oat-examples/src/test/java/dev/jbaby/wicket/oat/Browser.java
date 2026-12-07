package dev.jbaby.wicket.oat;

import org.apache.wicket.Component;
import org.apache.wicket.markup.html.link.AbstractLink;
import org.apache.wicket.request.Url;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.apache.wicket.util.visit.IVisitor;

/**
 * What a browser does with the page WicketTester rendered last: it clicks elements, ticks check boxes, chooses from
 * context menus and types into inputs, found by what the page rendered. For components rendered anew on every
 * request, such as a table's rows, whose paths change each time.
 */
public final class Browser {

    private final WicketTester tester;

    public Browser(WicketTester tester) {
        this.tester = tester;
    }

    /** Clicks the element with the id: a link is followed, an element with an Ajax click handler runs it. */
    public void click(String id) {
        Component element = rendered(id);
        if (element instanceof AbstractLink) {
            tester.clickLink(element);
        } else {
            tester.executeAjaxEvent(element, "click");
        }
    }

    /** Ticks or unticks the check box with the id, sending what a browser sends: its name with "on", or nothing. */
    public void tick(String id, boolean ticked) {
        if (ticked) {
            String name = TagTester.createTagByAttribute(tester.getLastResponseAsString(), "id", id).getAttribute("name");
            tester.getRequest().getPostParameters().setParameterValue(name, "on");
        }
        tester.executeAjaxEvent(rendered(id), "click");
    }

    /** Chooses the entry at the index, counted from 0, of the context menu of the element with the id. */
    public void chooseFromContextMenu(String id, int entry) {
        TagTester element = TagTester.createTagByAttribute(tester.getLastResponseAsString(), "id", id);
        tester.getRequest().getPostParameters().setParameterValue("action", String.valueOf(entry));
        tester.executeAjaxUrl(Url.parse(element.getAttribute("data-oat-context-url")));
    }

    /** Types the text into the input with the name, to be sent with the next request. */
    public void type(String name, String text) {
        tester.getRequest().getPostParameters().setParameterValue(name, text);
    }

    private Component rendered(String id) {
        Component element = tester.getLastRenderedPage().visitChildren(Component.class,
                (IVisitor<Component, Component>) (component, visit) -> {
                    if (id.equals(component.getMarkupId(false))) {
                        visit.stop(component);
                    }
                });
        if (element == null) {
            throw new AssertionError("The page has no element with the id " + id);
        }
        return element;
    }
}
