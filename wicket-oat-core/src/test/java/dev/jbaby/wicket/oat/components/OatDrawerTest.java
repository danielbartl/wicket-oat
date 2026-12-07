package dev.jbaby.wicket.oat.components;

import dev.jbaby.wicket.oat.components.form.OatTextField;
import org.apache.wicket.MarkupContainer;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.ajax.markup.html.AjaxLink;
import org.apache.wicket.markup.IMarkupResourceStreamProvider;
import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.panel.Fragment;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.resource.IResourceStream;
import org.apache.wicket.util.resource.StringResourceStream;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

/** OatDrawer: a dialog that slides in from an edge of the screen, with an X in its corner. It opens and confirms as an OatDialog does. */
class OatDrawerTest {

    private final WicketTester tester = new WicketTester();

    @BeforeEach
    void inEnglish() {
        tester.getSession().setLocale(Locale.US);
    }

    @Test
    void givenADrawer_whenRendered_thenItIsADialogAtTheEndOfTheScreen() {
        // given
        FilterDrawerPage page = new FilterDrawerPage();

        // when
        tester.startPage(page);

        // then
        TagTester dialog = dialogTag();
        assertThat(dialog.getAttribute("class")).isEqualTo("oat-drawer");
        assertThat(dialog.getAttribute("data-side")).isEqualTo("end");
    }

    @Test
    void givenADrawer_whenRendered_thenItsXIsANamedButtonThatClosesItInTheBrowser() {
        // given
        FilterDrawerPage page = new FilterDrawerPage();

        // when
        tester.startPage(page);

        // then
        TagTester close = tester.getTagByWicketId("close");
        assertThat(close.getAttribute("type")).isEqualTo("button");
        assertThat(close.getAttribute("command")).isEqualTo("close");
        assertThat(close.getAttribute("commandfor")).isEqualTo(dialogTag().getAttribute("id"));
        assertThat(close.getAttribute("aria-label")).isEqualTo("Close");
        assertThat(close.getAttribute("class")).contains("icon");
    }

    @Test
    void givenADrawer_whenRendered_thenTheXComesFirstAsItIsDrawnAtTheTopAndTheFocusScriptComesAlong() {
        // given
        FilterDrawerPage page = new FilterDrawerPage();

        // when
        tester.startPage(page);

        // then
        String response = tester.getLastResponseAsString();
        assertThat(response.indexOf("oat-dialog-close")).isLessThan(response.indexOf("<header"));
        assertThat(response).contains("wicket-oat");
    }

    @Test
    void givenATriggerLabel_whenRendered_thenTheTriggerOpensTheDrawerInTheBrowser() {
        // given
        FilterDrawerPage page = new FilterDrawerPage();

        // when
        tester.startPage(page);

        // then
        assertThat(tester.getTagByWicketId("trigger").getAttribute("commandfor")).isEqualTo(dialogTag().getAttribute("id"));
    }

    @ParameterizedTest(name = "{0} -> data-side={1}")
    @CsvSource({"START, start", "BOTTOM, bottom", "END, end"})
    void givenASide_whenRendered_thenTheDrawerSlidesInFromIt(OatDrawer.Side side, String dataSide) {
        // given
        FilterDrawerPage page = new FilterDrawerPage();
        page.drawer.setSide(side);

        // when
        tester.startPage(page);

        // then
        assertThat(dialogTag().getAttribute("data-side")).isEqualTo(dataSide);
    }

    @Test
    void givenAClosedDrawer_whenTheServerOpensIt_thenItShows() {
        // given
        FilterDrawerPage page = tester.startPage(new FilterDrawerPage());

        // when
        tester.clickLink("open");

        // then
        assertThat(page.drawer.isOpen()).isTrue();
        assertThat(tester.getLastResponseAsString()).contains("WicketOat.showDialog(");
    }

    @Test
    void givenAnOpenDrawerWithAnEmptyRequiredField_whenConfirmed_thenItStaysOpenAndOnConfirmDoesNotRun() {
        // given
        FilterDrawerPage page = tester.startPage(new FilterDrawerPage());
        tester.clickLink("open");
        tester.newFormTester("drawer:dialog:form").setValue("content:customer:input", "");

        // when
        tester.executeAjaxEvent("drawer:dialog:form:confirm", "click");

        // then
        assertThat(page.applied).isZero();
        assertThat(page.drawer.isOpen()).isTrue();
    }

    @Test
    void givenAnOpenDrawerWithValidInput_whenConfirmed_thenOnConfirmRunsTheModelIsUpdatedAndItCloses() {
        // given
        FilterDrawerPage page = tester.startPage(new FilterDrawerPage());
        tester.clickLink("open");
        tester.newFormTester("drawer:dialog:form").setValue("content:customer:input", "Initech");

        // when
        tester.executeAjaxEvent("drawer:dialog:form:confirm", "click");

        // then
        assertThat(page.applied).isEqualTo(1);
        assertThat(page.customer.getObject()).isEqualTo("Initech");
        assertThat(page.drawer.isOpen()).isFalse();
    }

    @Test
    void givenAnOpenDrawer_whenTheUserClosesItInTheBrowser_thenTheServerKnowsItIsClosed() {
        // given
        FilterDrawerPage page = tester.startPage(new FilterDrawerPage());
        tester.clickLink("open");

        // when
        tester.executeAjaxEvent("drawer:dialog", "close");

        // then
        assertThat(page.drawer.isOpen()).isFalse();
    }

    @Test
    void givenADrawerThatOnlyShowsSomething_whenRendered_thenItHasNoFooterNorCancelNorConfirmButKeepsItsX() {
        // given
        FilterDrawerPage page = new FilterDrawerPage();
        page.drawer.setFooterVisible(false);

        // when
        tester.startPage(page);

        // then: no footer at all, which also tells wicket-oat.js that Enter in a field submits nothing
        String response = tester.getLastResponseAsString();
        assertThat(response).doesNotContain("<footer");
        assertThat(TagTester.createTagByAttribute(response, "wicket:id", "cancel")).isNull();
        assertThat(TagTester.createTagByAttribute(response, "wicket:id", "confirm")).isNull();
        assertThat(tester.getTagByWicketId("close")).isNotNull();
    }

    @Test
    void givenNoTriggerLabel_whenRendered_thenThereIsNoTrigger() {
        // given
        OatDrawer drawer = new OatDrawer("drawer", (String) null, "Details");

        // when
        tester.startComponentInPage(drawer);

        // then
        assertThat(TagTester.createTagByAttribute(tester.getLastResponseAsString(), "wicket:id", "trigger")).isNull();
    }

    @Test
    void givenContentNoFooterAndASideSetInOneChain_whenRendered_thenTheDrawerHasThemAll() {
        // given
        OatDrawer drawer = new OatDrawer("drawer", "Details")
                .setContent(new Label(OatDialog.CONTENT_ID, "ACME"))
                .setFooterVisible(false)
                .setSide(OatDrawer.Side.START);

        // when
        tester.startComponentInPage(drawer);

        // then
        assertThat(tester.getTagByWicketId("content").getValue()).isEqualTo("ACME");
        assertThat(tester.getLastResponseAsString()).doesNotContain("<footer");
        assertThat(dialogTag().getAttribute("data-side")).isEqualTo("start");
    }

    @Test
    void givenAGermanUser_whenRendered_thenTheXIsNamedInGerman() {
        // given
        tester.getSession().setLocale(Locale.GERMAN);

        // when
        tester.startPage(new FilterDrawerPage());

        // then
        assertThat(tester.getTagByWicketId("close").getAttribute("aria-label")).isEqualTo("Schließen");
    }

    private TagTester dialogTag() {
        return TagTester.createTagByName(tester.getLastResponseAsString(), "dialog");
    }

    /** A filter drawer with a required field and a trigger button, and a link opening it from the server. */
    public static class FilterDrawerPage extends WebPage implements IMarkupResourceStreamProvider {

        public final Model<String> customer = Model.of("ACME");
        public final OatDrawer drawer;
        public int applied;

        public FilterDrawerPage() {
            drawer = new OatDrawer("drawer", "Filters", "Filter orders") {
                @Override
                protected void onConfirm(AjaxRequestTarget target) {
                    applied++;
                }
            };
            Fragment fields = new Fragment(OatDialog.CONTENT_ID, "fields", this);
            fields.add(new OatTextField<String>("customer", "Customer", customer).setRequired(true));
            drawer.setContent(fields);
            add(drawer);
            add(new AjaxLink<Void>("open") {
                @Override
                public void onClick(AjaxRequestTarget target) {
                    drawer.open(target);
                }
            });
        }

        @Override
        public IResourceStream getMarkupResourceStream(MarkupContainer container, Class<?> containerClass) {
            return new StringResourceStream("<html><body><div wicket:id='drawer'></div><a wicket:id='open'>Filters</a>"
                    + "<wicket:fragment wicket:id='fields'><div wicket:id='customer'></div></wicket:fragment></body></html>");
        }
    }
}
