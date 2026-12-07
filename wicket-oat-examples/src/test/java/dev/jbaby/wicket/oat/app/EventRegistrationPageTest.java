package dev.jbaby.wicket.oat.app;

import org.apache.wicket.protocol.http.WebApplication;
import org.apache.wicket.util.tester.FormTester;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The event registration form: labels from its properties file, submitted over Ajax, errors shown on the fields
 * in place and a toast on success.
 */
@SpringBootTest
class EventRegistrationPageTest {

    @Autowired
    private WebApplication wicketApp;

    private WicketTester tester;

    @BeforeEach
    void aTesterForTheExampleApp() {
        tester = new WicketTester(wicketApp);
    }

    @Test
    void givenTheRegistrationForm_whenOpened_thenItsLabelsComeFromThePagesPropertiesFile() {
        // given: EventRegistrationPage.properties

        // when
        tester.startPage(EventRegistrationPage.class);

        // then
        assertThat(labelOf("fullName")).isEqualTo("Full Name");
        assertThat(labelOf("subscribeNewsletter")).isEqualTo("Subscribe to Newsletter");
    }

    @Test
    void givenNoName_whenSubmitted_thenTheFieldShowsItsErrorInPlaceAndTheFormAsksToFixTheErrors() {
        // given
        tester.startPage(EventRegistrationPage.class);
        TagTester fullName = tester.getTagByWicketId("fullName");
        String feedbackId = fullName.getChild("wicket:id", "feedback").getAttribute("id");
        tester.newFormTester("registrationForm").setValue("fullName:input", "");

        // when
        tester.executeAjaxEvent("registrationForm:submit", "click");

        // then: the field's error is set by a script, without rendering the form again
        assertThat(tester.getLastResponseAsString())
                .contains("WicketOat.fieldFeedback(\"" + fullName.getAttribute("id") + "\",\"" + feedbackId + "\",\"'Full Name' is required.\",true)")
                .contains("Please fix the errors in the form.")
                .doesNotContain("ot.toast(");
    }

    @Test
    void givenANameAndAnEmail_whenSubmitted_thenAToastSaysTheRegistrationWasSuccessfulForThatName() {
        // given
        tester.startPage(EventRegistrationPage.class);
        FormTester form = tester.newFormTester("registrationForm");
        form.setValue("fullName:input", "Ada Lovelace");
        form.setValue("email:input", "ada@example.com");

        // when
        tester.executeAjaxEvent("registrationForm:submit", "click");

        // then
        assertThat(tester.getLastResponseAsString()).contains("ot.toast(\"Registration successful for Ada Lovelace!\"");
    }

    private String labelOf(String field) {
        return tester.getTagByWicketId(field).getChild("wicket:id", "label").getValue().trim();
    }
}
