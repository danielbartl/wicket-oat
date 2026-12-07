package dev.jbaby.wicket.oat.app;

import org.apache.wicket.protocol.http.WebApplication;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The form demo: plain inputs styled by Oat, and fields encapsulated in BaseOatField.
 */
@SpringBootTest
class FormPageTest {

    @Autowired
    private WebApplication wicketApp;

    private WicketTester tester;

    @BeforeEach
    void aTesterForTheExampleApp() {
        tester = new WicketTester(wicketApp);
    }

    @Test
    void givenTheFormDemo_whenOpened_thenItShowsPlainFieldsAndTheEncapsulatedOatFields() {
        // given: the page

        // when
        tester.startPage(FormPage.class);

        // then
        assertThat(tester.getTagByWicketId("nameField").getAttribute("data-field")).isEmpty();
        TagTester oatName = tester.getTagByWicketId("oatName");
        assertThat(oatName.getChild("wicket:id", "label").getValue()).isEqualTo("Oat Name");
        assertThat(oatName.getChild("wicket:id", "input").getAttribute("aria-required")).isEqualTo("true");
    }

}
