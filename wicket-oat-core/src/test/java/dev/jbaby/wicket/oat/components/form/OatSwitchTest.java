package dev.jbaby.wicket.oat.components.form;

import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** OatSwitch: an on/off setting, a check box shown and read as a switch. */
class OatSwitchTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenASwitch_whenRendered_thenItIsACheckBoxInTheRoleOfASwitch() {
        // given
        OatSwitch notifications = new OatSwitch("id", "Switch", Model.of(true));

        // when
        tester.startComponentInPage(notifications);

        // then
        TagTester input = tester.getTagByWicketId("input");
        assertThat(input.getAttribute("type")).isEqualTo("checkbox");
        assertThat(input.getAttribute("role")).isEqualTo("switch");
    }
}
