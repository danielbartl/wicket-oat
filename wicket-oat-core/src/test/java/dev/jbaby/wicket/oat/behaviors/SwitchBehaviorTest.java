package dev.jbaby.wicket.oat.behaviors;

import org.apache.wicket.markup.Markup;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** SwitchBehavior: any component as a check box shown and read as a switch, styled by Oat. */
class SwitchBehaviorTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenASwitchBehavior_whenRendered_thenTheTagHasTheRoleOfASwitch() {
        // given
        WebMarkupContainer container = new WebMarkupContainer("id");
        container.add(new SwitchBehavior());

        // when
        tester.startComponentInPage(container, Markup.of("<div wicket:id=\"id\"></div>"));

        // then
        assertThat(tester.getTagByWicketId("id").getAttribute("role")).isEqualTo("switch");
    }
}
