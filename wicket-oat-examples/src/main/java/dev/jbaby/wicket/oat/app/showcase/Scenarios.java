package dev.jbaby.wicket.oat.app.showcase;

import dev.jbaby.wicket.oat.util.SerializableConsumer;
import org.apache.wicket.ajax.AjaxRequestTarget;

import java.io.Serializable;
import java.util.List;

/**
 * The showcase's scenarios, in the groups of the website's component showcase. Each is
 * what a card there shows, built from the real components.
 */
public final class Scenarios {

    /** A group of scenarios under a heading. */
    public record Group(String name, List<Scenario> scenarios) implements Serializable {
    }

    public static final List<Group> ALL = List.of(
            new Group("General", GeneralScenarios.all()),
            new Group("Navigation", NavigationScenarios.all()),
            new Group("Overlays", OverlaysScenarios.all()),
            new Group("Data Display", DataDisplayScenarios.all()),
            new Group("Forms", FormsScenarios.all()),
            new Group("Feedback", FeedbackScenarios.all()));

    // For buttons and menu entries whose action doesn't matter here
    static final SerializableConsumer<AjaxRequestTarget> NOTHING = target -> {
    };

    private Scenarios() {
    }

    /** The scenario with the given id, or {@code null}. */
    public static Scenario find(String id) {
        return ALL.stream().flatMap(group -> group.scenarios().stream())
                .filter(scenario -> scenario.id().equals(id)).findFirst().orElse(null);
    }

    // A square in one color, as a stand-in for a photo
    static String square(String color) {
        return "data:image/svg+xml,%3Csvg%20xmlns='http://www.w3.org/2000/svg'%20width='64'%20height='64'%3E"
                + "%3Crect%20width='64'%20height='64'%20fill='" + color.replace("#", "%23") + "'/%3E%3C/svg%3E";
    }
}
