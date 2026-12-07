package dev.jbaby.wicket.oat.components;

import dev.jbaby.wicket.oat.Oat;
import dev.jbaby.wicket.oat.components.form.OatTextField;
import org.apache.wicket.MarkupContainer;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.ajax.markup.html.AjaxLink;
import org.apache.wicket.ajax.markup.html.form.AjaxButton;
import org.apache.wicket.markup.IMarkupResourceStreamProvider;
import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.markup.html.form.Button;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.resource.IResourceStream;
import org.apache.wicket.util.resource.StringResourceStream;

/** Pages that report messages, shown by an OatFeedbackPanel or as toasts. */
public final class FeedbackPages {

    private FeedbackPages() {
    }

    /** A form with a required Oat field, and Ajax actions that report messages without adding anything to the target. */
    public static class FeedbackPage extends WebPage implements IMarkupResourceStreamProvider {

        public FeedbackPage(boolean toasts) {
            if (toasts) {
                add(Oat.Behaviors.feedbackToasts());
            }
            add(new OatFeedbackPanel("feedback").setVisible(!toasts));

            Form<Void> form = new Form<>("form");
            add(form);
            form.add(new OatTextField<String>("name", "Name", Model.of("")).setRequired(true));
            form.add(new AjaxButton("submit") {
                @Override
                protected void onError(AjaxRequestTarget target) {
                    form.error("Please fix the errors.");
                }
            });

            add(new AjaxLink<Void>("success") {
                @Override
                public void onClick(AjaxRequestTarget target) {
                    success("Saved.");
                }
            });
            add(new AjaxLink<Void>("nothing") {
                @Override
                public void onClick(AjaxRequestTarget target) {
                }
            });
            add(new AjaxLink<Void>("several") {
                @Override
                public void onClick(AjaxRequestTarget target) {
                    fatal("Fatal.");
                    error("Failed.");
                    warn("Careful.");
                    info("Noted.");
                }
            });
        }

        @Override
        public IResourceStream getMarkupResourceStream(MarkupContainer container, Class<?> containerClass) {
            return new StringResourceStream("<html><body>"
                    + "<div wicket:id='feedback'></div>"
                    + "<form wicket:id='form'><div wicket:id='name'></div><button wicket:id='submit'>Go</button></form>"
                    + "<a wicket:id='success'>success</a><a wicket:id='nothing'>nothing</a><a wicket:id='several'>several</a>"
                    + "</body></html>");
        }
    }

    /** A form with a panel for its own messages (its fence), beside a page-wide panel or toasts. */
    public static class FencePage extends WebPage implements IMarkupResourceStreamProvider {

        public final Form<Void> form;

        public FencePage(boolean toasts) {
            if (toasts) {
                add(Oat.Behaviors.feedbackToasts());
            }
            add(new OatFeedbackPanel("feedback").setVisible(!toasts));

            form = new Form<>("form") {
                @Override
                protected void onError() {
                    error("Please fix the errors.");
                }
            };
            add(form);
            form.add(new OatFeedbackPanel("formFeedback", form));
            form.add(new OatTextField<String>("name", "Name", Model.of("")).setRequired(true));
            form.add(new AjaxButton("ajax") {
            });
            form.add(new Button("plain"));
            add(new AjaxLink<Void>("outside") {
                @Override
                public void onClick(AjaxRequestTarget target) {
                    success("Saved.");
                }
            });
        }

        @Override
        public IResourceStream getMarkupResourceStream(MarkupContainer container, Class<?> containerClass) {
            return new StringResourceStream("<html><body>"
                    + "<div wicket:id='feedback'></div>"
                    + "<form wicket:id='form'><div wicket:id='formFeedback'></div><div wicket:id='name'></div>"
                    + "<button wicket:id='ajax'>Ajax</button><button wicket:id='plain'>Plain</button></form>"
                    + "<a wicket:id='outside'>outside</a>"
                    + "</body></html>");
        }
    }

    /** The whole page is the fence of its feedback panel, and has the toasts too. */
    public static class PageFencePage extends WebPage implements IMarkupResourceStreamProvider {

        public PageFencePage() {
            add(Oat.Behaviors.feedbackToasts());
            add(new OatFeedbackPanel("feedback", this));
            add(new AjaxLink<Void>("save") {
                @Override
                public void onClick(AjaxRequestTarget target) {
                    success("Saved.");
                    getSession().info("Welcome back.");
                }
            });
        }

        @Override
        public IResourceStream getMarkupResourceStream(MarkupContainer container, Class<?> containerClass) {
            return new StringResourceStream("<html><body><div wicket:id='feedback'></div><a wicket:id='save'>save</a></body></html>");
        }
    }
}
