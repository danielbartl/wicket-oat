package dev.jbaby.wicket.oat.behaviors;

import dev.jbaby.wicket.oat.Oat;
import dev.jbaby.wicket.oat.WicketOats;
import dev.jbaby.wicket.oat.components.OatButton;
import dev.jbaby.wicket.oat.components.OatDialog;
import dev.jbaby.wicket.oat.components.OatSubmitButton;
import org.apache.wicket.Component;
import org.apache.wicket.MarkupContainer;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.ajax.markup.html.AjaxLink;
import org.apache.wicket.markup.IMarkupResourceStreamProvider;
import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.mock.MockApplication;
import org.apache.wicket.util.resource.IResourceStream;
import org.apache.wicket.util.resource.StringResourceStream;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The busy indicator: a button that opted in is marked aria-busy while its Ajax request runs, and ignores clicks
 * until it is done. Oat shows a spinner on it meanwhile.
 */
class AjaxBusyBehaviorTest {

    private final WicketTester tester = new WicketTester(new MockApplication() {
        @Override
        protected void init() {
            super.init();
            WicketOats.install(this);
        }
    });

    @AfterEach
    void tearDown() {
        tester.destroy();
    }

    @ParameterizedTest(name = "{0}: busy {1}")
    @CsvSource({
            "oat,    true",
            "marked, true",
            "plain,  false",
            "quiet,  false"
    })
    void givenButtonsThatOptedInOrNot_whenRendered_thenOnlyThoseThatOptedInAreMarkedBusyDuringTheirRequest(String button, boolean busy) {
        // given: an OatButton with the busy indicator, an AjaxLink with Oat.Behaviors.ajaxBusy(), and one of each without
        ButtonsPage page = new ButtonsPage();

        // when
        tester.startPage(page);

        // then
        assertThat(ajaxScriptOf(tester.getTagByWicketId(button)).contains("aria-busy")).isEqualTo(busy);
    }

    @ParameterizedTest
    @ValueSource(strings = {"oat", "marked"})
    void givenAButtonMarkedBusy_whenClicked_thenItsActionRuns(String button) {
        // given
        ButtonsPage page = tester.startPage(ButtonsPage.class);

        // when
        tester.executeAjaxEvent(button, "click");

        // then
        assertThat(page.clicks).containsExactly(button);
    }

    @Test
    void givenTheBusyIndicatorTurnedOnTwice_whenTheButtonRenders_thenItIsMarkedBusyOnce() {
        // given
        OatButton save = Oat.Components.button("save", "Save", target -> { }).setBusyIndicator(true).setBusyIndicator(true);

        // when
        tester.startPage(new OnePage(save, "<button wicket:id='save'></button>"));

        // then
        assertThat(timesMarkedBusy(ajaxScriptOf(tester.getTagByWicketId("save")))).isEqualTo(1);
    }

    @Test
    void givenTheBusyIndicatorTurnedOnAndOffAgain_whenTheButtonRenders_thenItIsNotMarkedBusy() {
        // given
        OatButton save = Oat.Components.button("save", "Save", target -> { }).setBusyIndicator(true).setBusyIndicator(false);

        // when
        tester.startPage(new OnePage(save, "<button wicket:id='save'></button>"));

        // then
        assertThat(ajaxScriptOf(tester.getTagByWicketId("save"))).doesNotContain("aria-busy");
    }

    @ParameterizedTest(name = "busy indicator {0}")
    @ValueSource(booleans = {true, false})
    void givenASubmitButtonWithOrWithoutTheBusyIndicator_whenRendered_thenItIsMarkedBusyOnlyWithIt(boolean busy) {
        // given
        Form<Void> form = new Form<>("form");
        form.add(new OatSubmitButton("save").setBusyIndicator(busy));

        // when
        tester.startPage(new OnePage(form, "<form wicket:id='form'><button wicket:id='save'>Save</button></form>"));

        // then
        assertThat(ajaxScriptOf(tester.getTagByWicketId("save")).contains("aria-busy")).isEqualTo(busy);
    }

    @ParameterizedTest(name = "busy indicator {0}")
    @ValueSource(booleans = {true, false})
    void givenADialogWithOrWithoutTheBusyIndicator_whenRendered_thenItsConfirmButtonIsMarkedBusyOnlyWithIt(boolean busy) {
        // given
        OatDialog dialog = new OatDialog("dialog", "Title").setBusyIndicator(busy);

        // when
        tester.startComponentInPage(dialog);

        // then
        assertThat(ajaxScriptOf(tester.getTagByWicketId("confirm")).contains("aria-busy")).isEqualTo(busy);
    }

    @Test
    void givenWicketOatInstalledTwice_whenABusyButtonRenders_thenItIsMarkedBusyOnce() {
        // given
        WicketOats.install(tester.getApplication());

        // when
        tester.startPage(ButtonsPage.class);

        // then
        assertThat(timesMarkedBusy(ajaxScriptOf(tester.getTagByWicketId("oat")))).isEqualTo(1);
    }

    /** The Ajax attributes script rendered for a tag, found by its id, in the whole page with its head. */
    private String ajaxScriptOf(TagTester tag) {
        String html = tester.getLastResponse().getDocument();
        int at = html.indexOf("\"c\":\"" + tag.getAttribute("id") + "\"");
        assertThat(at).as("Ajax script for %s", tag.getAttribute("id")).isNotNegative();
        return html.substring(html.lastIndexOf("Wicket.Ajax.ajax(", at), html.indexOf("});", at));
    }

    private static int timesMarkedBusy(String script) {
        return script.split("attrs\\.oatBusy=true", -1).length - 1;
    }

    /** A page with a head, for the scripts, holding one component in the given markup. */
    public static class OnePage extends WebPage implements IMarkupResourceStreamProvider {

        private final String body;

        public OnePage(Component component, String body) {
            this.body = body;
            add(component);
        }

        @Override
        public IResourceStream getMarkupResourceStream(MarkupContainer container, Class<?> containerClass) {
            return new StringResourceStream("<html><head></head><body>" + body + "</body></html>");
        }
    }

    public static class ButtonsPage extends WebPage implements IMarkupResourceStreamProvider {

        public final List<String> clicks = new ArrayList<>();

        public ButtonsPage() {
            add(Oat.Components.button("oat", "Save", target -> clicks.add("oat")).setBusyIndicator(true));
            add(Oat.Components.button("quiet", "Save", target -> clicks.add("quiet")));
            add(new AjaxLink<Void>("plain") {
                @Override
                public void onClick(AjaxRequestTarget target) {
                    clicks.add("plain");
                }
            });
            add(new AjaxLink<Void>("marked") {
                @Override
                public void onClick(AjaxRequestTarget target) {
                    clicks.add("marked");
                }
            }.add(Oat.Behaviors.ajaxBusy()));
        }

        @Override
        public IResourceStream getMarkupResourceStream(MarkupContainer container, Class<?> containerClass) {
            return new StringResourceStream("<html><body><button wicket:id='oat'></button><button wicket:id='quiet'></button>"
                    + "<a wicket:id='plain'>Plain</a><a wicket:id='marked'>Marked</a></body></html>");
        }
    }
}
