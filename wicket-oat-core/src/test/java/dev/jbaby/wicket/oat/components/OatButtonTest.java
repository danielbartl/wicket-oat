package dev.jbaby.wicket.oat.components;

import dev.jbaby.wicket.oat.Oat;
import dev.jbaby.wicket.oat.OatVariant;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.markup.Markup;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** OatButton: an Ajax link or button in Oat's button style that runs an action when clicked. */
class OatButtonTest {

    private static final String ON_A_LINK = "<a wicket:id='button'></a>";
    private static final String ON_A_BUTTON = "<button wicket:id='button'></button>";

    private final WicketTester tester = new WicketTester();
    private final List<String> clicks = new ArrayList<>();

    @Test
    void givenALabelWithMarkup_whenRendered_thenItIsAnOatButtonShowingTheLabelAsText() {
        // given
        OatButton button = OatButton.onClick("button", "Click <Me>", target -> clicks.add("clicked"));

        // when
        tester.startComponentInPage(button, Markup.of(ON_A_LINK));

        // then
        TagTester tag = tester.getTagByWicketId("button");
        assertThat(tag.getAttribute("class")).contains("button");
        assertThat(tag.getValue()).isEqualTo("Click &lt;Me&gt;");
    }

    @Test
    void givenAButtonTag_whenRendered_thenItIsOfTypeButtonSoItNeverSubmitsAForm() {
        // given
        OatButton button = OatButton.onClick("button", "Click Me", target -> clicks.add("clicked"));

        // when
        tester.startComponentInPage(button, Markup.of(ON_A_BUTTON));

        // then
        assertThat(tester.getTagByWicketId("button").getAttribute("type")).isEqualTo("button");
    }

    @Test
    void givenNoLabel_whenRendered_thenItKeepsTheBodyOfItsMarkup() {
        // given
        OatButton button = buttonWithoutALabel();

        // when
        tester.startComponentInPage(button, Markup.of("<button wicket:id='button' aria-label='Delete'><svg></svg></button>"));

        // then
        assertThat(tester.getTagByWicketId("button").getValue()).isEqualTo("<svg></svg>");
    }

    @Test
    void givenAnIconButtonWithAVariant_whenRendered_thenItHasOatsIconClassAndTheVariant() {
        // given
        OatButton button = buttonWithoutALabel()
                .setIcon(true)
                .setVariant(OatVariant.DANGER);

        // when
        tester.startComponentInPage(button, Markup.of("<button wicket:id='button' aria-label='Delete'><svg></svg></button>"));

        // then
        TagTester tag = tester.getTagByWicketId("button");
        assertThat(tag.getAttribute("class")).contains("icon");
        assertThat(tag.getAttribute("data-variant")).isEqualTo("danger");
    }

    @Test
    void givenASubclassOverridingOnClick_whenClicked_thenItsOnClickRuns() {
        // given
        tester.startComponentInPage(new OatButton("button", "Click Me") {
            @Override
            public void onClick(AjaxRequestTarget target) {
                clicks.add("clicked");
            }
        }, Markup.of(ON_A_LINK));

        // when
        tester.clickLink("button");

        // then
        assertThat(clicks).containsExactly("clicked");
    }

    @Test
    void givenAButtonMadeWithALambda_whenClicked_thenTheLambdaRuns() {
        // given
        tester.startComponentInPage(OatButton.onClick("button", "Save", target -> clicks.add("clicked")), Markup.of(ON_A_LINK));

        // when
        tester.executeAjaxEvent("button", "click");

        // then
        assertThat(clicks).containsExactly("clicked");
    }

    @Test
    void givenALabelModel_whenRendered_thenTheButtonShowsTheModelsText() {
        // given
        OatButton button = Oat.Components.button("button", Model.of("Click Me"), target -> clicks.add("clicked"));

        // when
        tester.startComponentInPage(button, Markup.of(ON_A_LINK));

        // then
        assertThat(tester.getTagByWicketId("button").getValue()).isEqualTo("Click Me");
    }

    @Test
    void givenAButtonMadeByTheOatFacade_whenClicked_thenTheLambdaRuns() {
        // given
        tester.startComponentInPage(Oat.Components.button("button", Model.of("Click Me"), target -> clicks.add("clicked")),
                Markup.of(ON_A_LINK));

        // when
        tester.clickLink("button");

        // then
        assertThat(clicks).containsExactly("clicked");
    }

    private OatButton buttonWithoutALabel() {
        return new OatButton("button") {
            @Override
            public void onClick(AjaxRequestTarget target) {
                clicks.add("clicked");
            }
        };
    }
}
