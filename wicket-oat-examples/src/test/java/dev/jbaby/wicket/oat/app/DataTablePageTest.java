package dev.jbaby.wicket.oat.app;

import dev.jbaby.wicket.oat.Browser;
import org.apache.wicket.protocol.http.WebApplication;
import org.apache.wicket.util.tester.FormTester;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The data table demo, in US English: invoices with Oat's columns, a selection with a bulk action to mark them
 * paid, and a search in the toolbar.
 */
@SpringBootTest
class DataTablePageTest {

    private static final String SEARCH_FORM = "dataTable:toolbar:searchForm";

    @Autowired
    private WebApplication wicketApp;

    private WicketTester tester;

    @BeforeEach
    void aTesterForTheExampleAppInUsEnglish() {
        tester = new WicketTester(wicketApp);
        tester.getSession().setLocale(Locale.US);
    }

    @Test
    void givenEightInvoices_whenTheDemoIsOpened_thenEachRowHasABoxToSelectItAndAMenuOfActions() {
        // given: the demo's invoices

        // when
        tester.startPage(DataTablePage.class);

        // then
        assertThat(tags("aria-label", "Select row")).hasSize(8);
        assertThat(tags("aria-label", "Actions")).hasSize(8);
    }

    @Test
    void givenAnInvoiceInDollars_whenTheDemoIsOpened_thenItsAmountIsInDollars() {
        // given: INV-1001, $137.50

        // when
        tester.startPage(DataTablePage.class);

        // then
        assertThat(tester.getLastResponseAsString()).contains("$137.50");
    }

    @Test
    void givenOpenAndPaidInvoices_whenTheDemoIsOpened_thenTheirStatusesAreBadgesInTheirVariants() {
        // given: the demo's invoices

        // when
        tester.startPage(DataTablePage.class);

        // then
        assertThat(tester.getLastResponseAsString())
                .contains("class=\"badge\" data-variant=\"secondary\">Open<")
                .contains("class=\"badge\" data-variant=\"success\">Paid<");
    }

    @Test
    void givenNothingSelected_whenTheFirstInvoiceIsTicked_thenTheBulkActionsCountOne() {
        // given
        tester.startPage(DataTablePage.class);

        // when
        new Browser(tester).tick(firstRowsBox(), true);

        // then
        assertThat(tester.getTagByWicketId("count").getValue()).isEqualTo("1 selected");
    }

    @Test
    void givenTheFirstInvoiceSelected_whenMarkedAsPaid_thenTheResponseSaysSoAndTheBulkActionsAreGone() {
        // given
        tester.startPage(DataTablePage.class);
        new Browser(tester).tick(firstRowsBox(), true);

        // when
        tester.executeAjaxEvent("dataTable:bulkActions:actions:0:action", "click");

        // then
        assertThat(tester.getLastResponseAsString()).contains("1 invoices marked as paid.");
        assertThat(tester.getTagByWicketId("count")).isNull();
    }

    @Test
    void givenTheInvoices_whenGlobexIsSearchedFor_thenOnlyGlobexsFourInvoicesAreListed() {
        // given: Globex has INV-1001, 1007, 1013 and 1019
        tester.startPage(DataTablePage.class);
        FormTester search = tester.newFormTester(SEARCH_FORM);
        search.setValue("search:input", "globex");

        // when
        tester.executeAjaxEvent(SEARCH_FORM + ":search:input", "input");

        // then
        assertThat(tags("aria-label", "Select row")).hasSize(4);
        assertThat(tester.getLastResponseAsString())
                .contains(">INV-1001<", ">INV-1007<", ">INV-1013<", ">INV-1019<")
                .doesNotContain("Initech");
    }

    private String firstRowsBox() {
        return tags("aria-label", "Select row").get(0).getAttribute("id");
    }

    private List<TagTester> tags(String attribute, String value) {
        return TagTester.createTagsByAttribute(tester.getLastResponseAsString(), attribute, value, false);
    }
}
