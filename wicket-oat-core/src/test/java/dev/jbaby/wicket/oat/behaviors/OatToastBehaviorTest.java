package dev.jbaby.wicket.oat.behaviors;

import dev.jbaby.wicket.oat.OatVariant;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.ajax.markup.html.AjaxLink;
import org.apache.wicket.markup.Markup;
import org.apache.wicket.util.lang.Args;
import org.apache.wicket.util.tester.WicketTester;
import org.danekja.java.util.function.serializable.SerializableConsumer;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** OatToastBehavior.toast: a message as an Oat toast, shown by the response to an Ajax request. */
class OatToastBehaviorTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenAnAjaxRequestToastingASuccessWithATitle_whenItRuns_thenTheResponseShowsTheToastInTheSuccessVariant() {
        // given
        clicking(target -> OatToastBehavior.toast(target, "Message", OatVariant.SUCCESS, "Title"));

        // when
        tester.clickLink("toast");

        // then
        assertThat(tester.getLastResponseAsString()).contains("ot.toast(\"Message\", \"Title\", {variant: \"success\"})");
    }

    @Test
    void givenAnAjaxRequestToastingADanger_whenItRuns_thenTheToastIsInTheDangerVariant() {
        // given
        clicking(target -> OatToastBehavior.toast(target, "Message", OatVariant.DANGER));

        // when
        tester.clickLink("toast");

        // then
        assertThat(tester.getLastResponseAsString()).contains("ot.toast(\"Message\", null, {variant: \"danger\"})");
    }

    @Test
    void givenAnAjaxRequestToastingAMessageAlone_whenItRuns_thenTheToastHasNoVariant() {
        // given
        clicking(target -> OatToastBehavior.toast(target, "Message"));

        // when
        tester.clickLink("toast");

        // then
        assertThat(tester.getLastResponseAsString()).contains("ot.toast(\"Message\", null, {})");
    }

    @Test
    void givenAMessageTryingToEndTheScriptsString_whenToasted_thenItIsEscapedSoItStaysText() {
        // given: a backslash before the quote used to end the string early and run alert(1)
        clicking(target -> OatToastBehavior.toast(target, "a\\'); alert(1); //\nline2 \"q\" </script>", null, "it's"));

        // when
        tester.clickLink("toast");

        // then
        assertThat(tester.getLastResponseAsString())
                .contains("ot.toast(\"a\\\\'); alert(1); //\\nline2 \\\"q\\\" <\\/script>\", \"it's\", {})");
    }

    /** Renders a link "toast" running the action over Ajax. */
    private void clicking(SerializableConsumer<AjaxRequestTarget> action) {
        Args.notNull(action, "action");
        tester.startComponentInPage(new AjaxLink<Void>("toast") {
            @Override
            public void onClick(AjaxRequestTarget target) {
                action.accept(target);
            }
        }, Markup.of("<a wicket:id='toast'>Toast</a>"));
    }
}
