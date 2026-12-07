package dev.jbaby.wicket.oat.behaviors;

import dev.jbaby.wicket.oat.components.OatLoginForm;
import dev.jbaby.wicket.oat.components.OatSubmitButton;
import dev.jbaby.wicket.oat.components.OatWizard;
import org.apache.wicket.MarkupContainer;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.markup.IMarkupResourceStreamProvider;
import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.util.resource.IResourceStream;
import org.apache.wicket.util.resource.StringResourceStream;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * NestedFormButtonBehavior: the submit button of a form nested in a page's form renders as a plain button, as else
 * Enter in a field of the page's form could click it, being that form's first submit button. It still submits its
 * own form over Ajax. Wicket Oat's own form buttons have it.
 */
class NestedFormButtonBehaviorTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenAFormNestedInAPageFormAndAFormBeside_whenRendered_thenOnlyTheNestedFormsButtonIsAPlainButton() {
        // given
        FormsPage page = new FormsPage();

        // when
        tester.startPage(page);

        // then
        assertThat(tester.getTagByWicketId("innerSave").getAttribute("type")).isEqualTo("button");
        assertThat(tester.getTagByWicketId("outerSave").getAttribute("type")).isEqualTo("submit");
        assertThat(tester.getTagByWicketId("ownSave").getAttribute("type")).isEqualTo("submit");
    }

    @Test
    void givenANestedFormsPlainButton_whenClicked_thenItSubmitsItsOwnFormOverAjax() {
        // given
        FormsPage page = tester.startPage(FormsPage.class);

        // when
        tester.executeAjaxEvent("outer:inner:innerSave", "click");

        // then
        assertThat(page.saved).containsExactly("inner");
    }

    @Test
    void givenAWizardInAPageForm_whenRendered_thenItsNextButtonIsAPlainButton() {
        // given
        LibraryFormsPage page = new LibraryFormsPage();

        // when
        tester.startPage(page);

        // then
        assertThat(tester.getTagByWicketId("next").getAttribute("type")).isEqualTo("button");
    }

    @Test
    void givenAWizardInAPageFormOnItsLastStep_whenRendered_thenItsFinishButtonIsAPlainButton() {
        // given
        LibraryFormsPage page = tester.startPage(LibraryFormsPage.class);
        tester.executeAjaxEvent("form:wizard:form:next", "click");

        // when
        tester.startPage(page);

        // then
        assertThat(tester.getTagByWicketId("finish").getAttribute("type")).isEqualTo("button");
    }

    @Test
    void givenALoginFormInAPageForm_whenRendered_thenSignInIsAPlainButtonThatEnterInTheLoginFormStillClicks() {
        // given
        LibraryFormsPage page = new LibraryFormsPage();

        // when
        tester.startPage(page);

        // then
        TagTester signIn = tester.getTagByWicketId("signIn");
        String loginForm = tester.getTagByWicketId("login").getChild("wicket:id", "form").getAttribute("id");
        assertThat(signIn.getAttribute("type")).isEqualTo("button");
        assertThat(tester.getLastResponseAsString())
                .contains("Wicket.Event.add('" + loginForm + "', 'keypress'")
                .contains("document.getElementById('" + signIn.getAttribute("id") + "')");
    }

    @Test
    void givenALabel_whenTheBehaviorIsAddedToIt_thenItIsRejectedAsItIsForButtons() {
        // given
        Label label = new Label("label");

        // when
        Throwable thrown = catchThrowable(() -> label.add(new NestedFormButtonBehavior()));

        // then
        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }

    /** A page form with a form nested in it, and a form of its own beside them; each Save logs its form. */
    public static class FormsPage extends WebPage implements IMarkupResourceStreamProvider {

        public final List<String> saved = new ArrayList<>();

        public FormsPage() {
            Form<Void> outer = new Form<>("outer");
            add(outer);
            Form<Void> inner = new Form<>("inner");
            outer.add(inner);
            inner.add(OatSubmitButton.onSubmit("innerSave", "Save", target -> saved.add("inner")));
            outer.add(OatSubmitButton.onSubmit("outerSave", "Save", target -> saved.add("outer")));
            Form<Void> own = new Form<>("own");
            add(own);
            own.add(OatSubmitButton.onSubmit("ownSave", "Save", target -> saved.add("own")));
        }

        @Override
        public IResourceStream getMarkupResourceStream(MarkupContainer container, Class<?> containerClass) {
            return new StringResourceStream("<html><body>"
                    + "<form wicket:id='outer'><form wicket:id='inner'><button wicket:id='innerSave' type='submit'></button></form>"
                    + "<button wicket:id='outerSave' type='submit'></button></form>"
                    + "<form wicket:id='own'><button wicket:id='ownSave' type='submit'></button></form>"
                    + "</body></html>");
        }
    }

    /** A wizard and a login form inside a page's form. */
    public static class LibraryFormsPage extends WebPage implements IMarkupResourceStreamProvider {

        public LibraryFormsPage() {
            Form<Void> form = new Form<>("form");
            add(form);
            form.add(new OatWizard("wizard") {
                @Override
                protected void onFinish(AjaxRequestTarget target) {
                }
            }.addStep("One", Label::new).addStep("Two", Label::new));
            form.add(new OatLoginForm("login") {
                @Override
                protected boolean signIn(String username, String password, boolean rememberMe) {
                    return false;
                }
            });
        }

        @Override
        public IResourceStream getMarkupResourceStream(MarkupContainer container, Class<?> containerClass) {
            return new StringResourceStream(
                    "<html><body><form wicket:id='form'><div wicket:id='wizard'></div><div wicket:id='login'></div></form></body></html>");
        }
    }
}
