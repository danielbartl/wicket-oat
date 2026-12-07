package dev.jbaby.wicket.oat.app.showcase;

import dev.jbaby.wicket.oat.Oat;
import dev.jbaby.wicket.oat.OatVariant;
import dev.jbaby.wicket.oat.behaviors.ButtonBehavior;
import dev.jbaby.wicket.oat.behaviors.TooltipBehavior;
import dev.jbaby.wicket.oat.components.OatButton;
import dev.jbaby.wicket.oat.components.OatFeedbackPanel;
import org.apache.wicket.markup.html.WebMarkupContainer;

import java.util.List;

/** The showcase's Feedback group: toasts, messages, tooltips and busy buttons. */
final class FeedbackScenarios {

    private FeedbackScenarios() {
    }

    static List<Scenario> all() {
        return List.of(
                Scenario.of("toasts", "Toasts", "success(\"Saved.\") + Oat.Behaviors.feedbackToasts()", """
                        <button wicket:id="success"></button>
                        <button wicket:id="danger"></button>""", c -> {
                    c.add(Oat.Behaviors.feedbackToasts());
                    c.add(OatButton.onClick("success", "Success toast", target -> c.success("Changes saved successfully.")),
                            OatButton.onClick("danger", "Danger toast", target -> c.error("Something went wrong."))
                                    .setVariant(OatVariant.DANGER).setStyle(ButtonBehavior.Style.OUTLINE));
                }),

                Scenario.of("feedback-panel", "OatFeedbackPanel", "add(new OatFeedbackPanel(\"feedback\"))", """
                        <div wicket:id="feedback"></div>""", c -> {
                    // Fenced to its card, so the other cards' messages stay out of it
                    c.add(new OatFeedbackPanel("feedback", c));
                    c.success("Your changes were saved.");
                    c.error("The server could not be reached.");
                }).asBlock(),

                Scenario.of("tooltip", "TooltipBehavior", "Oat.Behaviors.tooltip(text)", """
                        <button wicket:id="saved" type="button">Hover me</button>
                        <button wicket:id="below" type="button">And me</button>""", c -> c.add(
                        new WebMarkupContainer("saved").add(Oat.Behaviors.button(), Oat.Behaviors.tooltip("Saved to your account")),
                        new WebMarkupContainer("below").add(Oat.Behaviors.button().setStyle(ButtonBehavior.Style.OUTLINE),
                                Oat.Behaviors.tooltip("Shown below").setPlacement(TooltipBehavior.Placement.BOTTOM)))),

                Scenario.of("busy-button", "Busy buttons", "button.setBusyIndicator(true) · Oat.Behaviors.ajaxBusy()", """
                        <button wicket:id="save"></button>""", c -> c.add(
                        OatButton.onClick("save", "Save (takes 2 seconds)", target -> pause(2000))
                                .setBusyIndicator(true))));
    }

    // A slow action, for the busy indicator to show
    private static void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
