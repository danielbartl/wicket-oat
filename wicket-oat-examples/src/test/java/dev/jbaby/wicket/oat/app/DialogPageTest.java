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
 * The dialog demo: a dialog asking to delete, a table of people each with an Edit dialog and a Details drawer,
 * and a drawer of filters.
 */
@SpringBootTest
class DialogPageTest {

    private static final String EDIT_FORM = "editDialog:dialog:form";
    private static final String FILTERS_FORM = "filtersDrawer:dialog:form";

    @Autowired
    private WebApplication wicketApp;

    private WicketTester tester;

    @BeforeEach
    void aTesterForTheExampleApp() {
        tester = new WicketTester(wicketApp);
    }

    @Test
    void givenTheDeleteDialog_whenThePageIsOpened_thenItIsADialogItsButtonOpensAskingDeleteItem() {
        // given: the page

        // when
        tester.startPage(DialogPage.class);

        // then
        TagTester deleteDialog = tester.getTagByWicketId("deleteDialog");
        TagTester dialog = deleteDialog.getChild("wicket:id", "dialog");
        assertThat(dialog.getName()).isEqualTo("dialog");
        assertThat(deleteDialog.getChild("wicket:id", "trigger").getAttribute("commandfor")).isEqualTo(dialog.getAttribute("id"));
        assertThat(dialog.getChild("wicket:id", "header").getValue()).isEqualTo("Delete item?");
    }

    @Test
    void givenThePeople_whenGracesEditIsClicked_thenTheEditDialogShowsHerName() {
        // given: Ada Lovelace and Grace Hopper
        tester.startPage(DialogPage.class);

        // when
        tester.clickLink("people:rows:1:edit");

        // then
        assertThat(tester.getLastResponseAsString()).contains("value=\"Grace Hopper\"");
    }

    @Test
    void givenGracesEditDialogWithTheNameCleared_whenSaved_thenItSaysTheNameIsRequiredAndStaysOpen() {
        // given
        tester.startPage(DialogPage.class);
        tester.clickLink("people:rows:1:edit");
        tester.newFormTester(EDIT_FORM).setValue("content:name:input", "");

        // when
        tester.executeAjaxEvent(EDIT_FORM + ":confirm", "click");

        // then
        assertThat(tester.getLastResponseAsString())
                .contains("&#039;Name&#039; is required.")
                .doesNotContain(".close()");
    }

    @Test
    void givenGracesEditDialogWithANewName_whenSaved_thenTheDialogClosesAToastSaysSoAndTheTableShowsTheNewName() {
        // given
        tester.startPage(DialogPage.class);
        tester.clickLink("people:rows:1:edit");
        tester.newFormTester(EDIT_FORM).setValue("content:name:input", "Grace B. Hopper");

        // when
        tester.executeAjaxEvent(EDIT_FORM + ":confirm", "click");

        // then
        String response = tester.getLastResponseAsString();
        assertThat(response).contains(".close()").contains("ot.toast(\"Saved Grace B. Hopper.\"");
        assertThat(TagTester.createTagByAttribute(response, "wicket:id", "people").getMarkup()).contains("Grace B. Hopper");
    }

    @Test
    void givenTheFiltersDrawer_whenThePageIsOpened_thenItsButtonSaysFilters() {
        // given: the page

        // when
        tester.startPage(DialogPage.class);

        // then
        assertThat(tester.getTagByWicketId("filtersDrawer").getChild("wicket:id", "triggerLabel").getValue()).isEqualTo("Filters");
    }

    @Test
    void givenTheFiltersDrawer_whenPaidAndOverdueOnlyAreApplied_thenAToastSaysWhichOrdersAreShown() {
        // given
        tester.startPage(DialogPage.class);
        FormTester filters = tester.newFormTester(FILTERS_FORM);
        filters.select("content:status:input", 1);
        filters.setValue("content:overdueOnly:input", "true");

        // when
        tester.executeAjaxEvent(FILTERS_FORM + ":confirm", "click");

        // then
        assertThat(tester.getLastResponseAsString()).contains("ot.toast(\"Showing paid orders, overdue only.\"");
    }

    @Test
    void givenThePeople_whenAdasDetailsAreClicked_thenADrawerShowsHerWithoutCancelOrConfirm() {
        // given: Ada Lovelace first
        tester.startPage(DialogPage.class);

        // when
        tester.clickLink("people:rows:0:details");

        // then
        TagTester drawer = TagTester.createTagByAttribute(tester.getLastResponseAsString(), "wicket:id", "detailsDrawer");
        assertThat(drawer.getChild("wicket:id", "header").getValue()).isEqualTo("Ada Lovelace");
        assertThat(drawer.getMarkup()).contains("ada@example.com");
        assertThat(drawer.getChild("wicket:id", "confirm")).isNull();
        assertThat(drawer.getChild("wicket:id", "cancel")).isNull();
    }
}
