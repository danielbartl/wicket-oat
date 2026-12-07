package dev.jbaby.wicket.oat.components;

import dev.jbaby.wicket.oat.Oat;
import dev.jbaby.wicket.oat.components.form.OatTextField;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * OatWizard: a form in steps, shown as Oat steps above it. Next validates the current step before moving on, the
 * number of a finished step goes back to it, and Finish on the last step runs the wizard's action.
 */
class OatWizardTest {

    private final WicketTester tester = new WicketTester();
    private final Model<String> name = new Model<>();
    private final Model<String> email = new Model<>();
    private final List<String> finished = new ArrayList<>();

    @Test
    void givenThreeSteps_whenRendered_thenTheFirstIsTheCurrentStepAndTheOthersAreUpcoming() {
        // given
        OatWizard signUp = signUp();

        // when
        tester.startComponentInPage(signUp);

        // then
        assertThat(stepStates()).containsExactly("current", "upcoming", "upcoming");
        assertThat(tags("items").get(0).getAttribute("aria-current")).isEqualTo("step");
    }

    @Test
    void givenTheFirstStep_whenRendered_thenThereIsNeitherBackNorFinish() {
        // given
        OatWizard signUp = signUp();

        // when
        tester.startComponentInPage(signUp);

        // then
        assertThat(tester.getTagByWicketId("back")).isNull();
        assertThat(tester.getTagByWicketId("finish")).isNull();
    }

    @Test
    void givenAnEmptyRequiredFieldOnTheFirstStep_whenNextIsClicked_thenItStaysThereShowingTheError() {
        // given
        tester.startComponentInPage(signUp());

        // when
        tester.executeAjaxEvent("wizard:form:next", "click");

        // then
        assertThat(stepStates()).containsExactly("current", "upcoming", "upcoming");
        assertThat(tester.getLastResponseAsString()).contains("data-field=\"error\"");
    }

    @Test
    void givenTheFirstStepFilledIn_whenNextIsClicked_thenTheFirstIsDoneAndTheSecondIsTheCurrentStep() {
        // given
        tester.startComponentInPage(signUp());
        tester.newFormTester("wizard:form").setValue("body:input", "Ada");

        // when
        tester.executeAjaxEvent("wizard:form:next", "click");

        // then
        assertThat(stepStates()).containsExactly("done", "current", "upcoming");
    }

    @Test
    void givenTheSecondStep_whenTheFirstStepsNumberIsClicked_thenTheFirstIsTheCurrentStepAgainWithItsInput() {
        // given
        tester.startComponentInPage(signUp());
        next("Ada");

        // when
        tester.clickLink("wizard:steps:list:items:0:link");

        // then
        assertThat(stepStates()).containsExactly("current", "upcoming", "upcoming");
        assertThat(tester.getTagByWicketId("input").getAttribute("value")).isEqualTo("Ada");
    }

    @Test
    void givenTheLastStep_whenRendered_thenThereIsFinishButNoNext() {
        // given
        tester.startComponentInPage(signUp());
        next("Ada");

        // when
        next("ada@example.com");

        // then
        assertThat(stepStates()).containsExactly("done", "done", "current");
        assertThat(tester.getTagByWicketId("next")).isNull();
        assertThat(tester.getTagByWicketId("finish")).isNotNull();
    }

    @Test
    void givenEveryStepFilledIn_whenFinishIsClicked_thenTheWizardsActionGetsTheInput() {
        // given
        tester.startComponentInPage(signUp());
        next("Ada");
        next("ada@example.com");

        // when
        tester.executeAjaxEvent("wizard:form:finish", "click");

        // then
        assertThat(finished).containsExactly("Ada ada@example.com");
    }

    @Test
    void givenOnNextReportingAnError_whenNextIsClicked_thenTheUserStaysOnTheStep() {
        // given
        OatWizard wizard = new OatWizard("wizard") {
            @Override
            protected void onNext(int step, AjaxRequestTarget target) {
                error("Not yet");
            }

            @Override
            protected void onFinish(AjaxRequestTarget target) {
            }
        };
        wizard.addStep("One", id -> new Label(id, "1")).addStep("Two", id -> new Label(id, "2"));
        tester.startComponentInPage(wizard);

        // when
        tester.executeAjaxEvent("wizard:form:next", "click");

        // then
        assertThat(stepStates()).containsExactly("current", "upcoming");
    }

    @Test
    void givenAWizardWithoutSteps_whenRendered_thenItFails() {
        // given
        OatWizard empty = Oat.Components.wizard("w", target -> { });

        // when
        Throwable thrown = catchThrowable(() -> tester.startComponentInPage(empty));

        // then
        assertThat(thrown).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void givenAWizardWithOneStep_whenTheSecondIsMadeCurrent_thenItIsRejected() {
        // given
        OatWizard wizard = Oat.Components.wizard("w", target -> { }).addStep("One", id -> new Label(id));

        // when
        Throwable thrown = catchThrowable(() -> wizard.setCurrentStep(1));

        // then
        assertThat(thrown).isInstanceOf(IndexOutOfBoundsException.class);
    }

    /** A name, an email and a review, each name and email required. */
    private OatWizard signUp() {
        return Oat.Components.wizard("wizard", target -> finished.add(name.getObject() + " " + email.getObject()))
                .addStep("Name", id -> new OatTextField<>(id, "Name", name).setRequired(true))
                .addStep("Email", id -> new OatTextField<>(id, "Email", email).setRequired(true))
                .addStep("Review", id -> new Label(id, "All set"));
    }

    /** Fills in the current step's field and clicks Next. */
    private void next(String value) {
        tester.newFormTester("wizard:form").setValue("body:input", value);
        tester.executeAjaxEvent("wizard:form:next", "click");
    }

    private List<String> stepStates() {
        return tags("items").stream().map(step -> step.getAttribute("data-state")).toList();
    }

    private List<TagTester> tags(String wicketId) {
        return TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "wicket:id", wicketId, false);
    }
}
