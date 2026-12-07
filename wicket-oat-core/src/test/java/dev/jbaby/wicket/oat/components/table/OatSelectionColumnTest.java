package dev.jbaby.wicket.oat.components.table;

import dev.jbaby.wicket.oat.Browser;
import dev.jbaby.wicket.oat.components.OatDataTable;
import dev.jbaby.wicket.oat.components.table.InvoiceTablePage.Invoice;
import org.apache.wicket.extensions.markup.html.repeater.data.table.IColumn;
import org.apache.wicket.extensions.markup.html.repeater.util.SortableDataProvider;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Iterator;
import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * OatSelectionColumn: a check box for each row and one for all rows of the page; with rows selected, a bar of bulk
 * actions shows. InvoiceTablePage has INV-1 and INV-2 on its first page, INV-3 on the second, and an Export action.
 * AccountsPage keeps only the keys of the rows selected, as rows loaded from a database are new instances in every
 * request; its Archive action gets the rows looked up again, or loaded by key if it has a loader.
 */
class OatSelectionColumnTest {

    private static final String NEXT_PAGE = "table:table:bottomToolbars:toolbars:2:span:navigator:next";
    private static final String BULK_ACTION = "table:bulkActions:actions:0:action";
    private static final String CLEAR = "table:bulkActions:clear";

    private final WicketTester tester = new WicketTester();
    private final Browser browser = new Browser(tester);

    @BeforeEach
    void inEnglish() {
        tester.getSession().setLocale(Locale.ENGLISH);
    }

    // --- Selecting rows ---

    @Test
    void givenASelectionColumn_whenRendered_thenEachRowAndTheHeaderHaveACheckBoxAndThereIsNoBulkBar() {
        // given: InvoiceTablePage's

        // when
        tester.startPage(InvoiceTablePage.class);

        // then
        assertThat(rowChecks()).hasSize(2);
        assertThat(tags("aria-label", "Select all rows on this page")).hasSize(1);
        assertThat(tester.getTagByWicketId("bulkActions")).isNull();
    }

    @Test
    void givenNothingSelected_whenTheFirstRowIsTicked_thenItIsSelectedAndTheBulkBarCountsOne() {
        // given
        InvoiceTablePage page = tester.startPage(InvoiceTablePage.class);

        // when
        browser.tick(rowChecks().get(0), true);

        // then
        assertThat(page.selected.getObject()).extracting(Invoice::number).containsExactly("INV-1");
        assertThat(tester.getTagByWicketId("count").getValue()).isEqualTo("1 selected");
    }

    @Test
    void givenTheFirstRowSelected_whenItIsUnticked_thenNothingIsSelected() {
        // given
        InvoiceTablePage page = tester.startPage(InvoiceTablePage.class);
        String first = rowChecks().get(0);
        browser.tick(first, true);

        // when
        browser.tick(first, false);

        // then
        assertThat(page.selected.getObject()).isEmpty();
    }

    @Test
    void givenNothingSelected_whenSelectAllIsTicked_thenTheRowsOfThePageAreSelected() {
        // given
        InvoiceTablePage page = tester.startPage(InvoiceTablePage.class);

        // when
        browser.tick(selectAll(), true);

        // then
        assertThat(page.selected.getObject()).extracting(Invoice::number).containsExactlyInAnyOrder("INV-1", "INV-2");
    }

    @Test
    void givenTheFirstPageSelected_whenTheRowOfTheNextPageIsTicked_thenAllThreeAreSelected() {
        // given
        InvoiceTablePage page = tester.startPage(InvoiceTablePage.class);
        browser.tick(selectAll(), true);
        tester.clickLink(NEXT_PAGE);

        // when
        browser.tick(rowChecks().get(0), true);

        // then
        assertThat(page.selected.getObject()).extracting(Invoice::number).containsExactlyInAnyOrder("INV-1", "INV-2", "INV-3");
    }

    @Test
    void givenARowSelected_whenTheSelectionIsCleared_thenNothingIsSelected() {
        // given
        InvoiceTablePage page = tester.startPage(InvoiceTablePage.class);
        browser.tick(rowChecks().get(0), true);

        // when
        tester.executeAjaxEvent(CLEAR, "click");

        // then
        assertThat(page.selected.getObject()).isEmpty();
    }

    // --- Bulk actions ---

    @Test
    void givenAllThreeSelected_whenTheBulkActionRuns_thenItGetsTheRowsAndClearsTheSelectionInTheTableRenderedAgain() {
        // given
        InvoiceTablePage page = tester.startPage(InvoiceTablePage.class);
        browser.tick(selectAll(), true);
        tester.clickLink(NEXT_PAGE);
        browser.tick(rowChecks().get(0), true);

        // when
        tester.executeAjaxEvent(BULK_ACTION, "click");

        // then
        assertThat(page.log).containsExactly("export [INV-1, INV-2, INV-3]");
        assertThat(page.selected.getObject()).isEmpty();
        assertThat(tags("aria-label", "Select row")).as("the table's rows, rendered again").isNotEmpty()
                .extracting(box -> box.getAttribute("checked")).containsOnlyNulls();
    }

    @Test
    void givenATableWithoutASelectionColumn_whenABulkActionIsAdded_thenItIsRejected() {
        // given
        List<IColumn<Invoice, String>> columns = List.of(new OatDateColumn<>(Model.of("Due"), Invoice::due));
        OatDataTable<Invoice, String> table = new OatDataTable<>("t", columns, new NoInvoices(), 10);

        // when
        Throwable thrown = catchThrowable(() -> table.addBulkAction("Export", (target, rows) -> { }));

        // then
        assertThat(thrown).isInstanceOf(IllegalStateException.class);
    }

    // --- Querying the data provider ---

    @Test
    void givenATable_whenRendered_thenTheDataProviderIsQueriedOnceForItsRows() {
        // given
        InvoiceTablePage page = tester.startPage(InvoiceTablePage.class);
        page.rowQueries = 0;

        // when
        tester.startPage(page);

        // then
        assertThat(page.rowQueries).isEqualTo(1);
    }

    @Test
    void givenATableRendered_whenARowIsTicked_thenTheSelectAllBoxIsRenderedAgainWithoutQueryingTheDataProvider() {
        // given
        InvoiceTablePage page = tester.startPage(InvoiceTablePage.class);
        page.rowQueries = 0;

        // when
        browser.tick(rowChecks().get(0), true);

        // then
        assertThat(page.rowQueries).isZero();
    }

    @Test
    void givenARowTicked_whenSelectAllIsTicked_thenTheRowsOfThePageAreSelectedWithOneQueryToRenderTheTableAgain() {
        // given
        InvoiceTablePage page = tester.startPage(InvoiceTablePage.class);
        String selectAll = selectAll();
        browser.tick(rowChecks().get(0), true);
        page.rowQueries = 0;

        // when
        browser.tick(selectAll, true);

        // then
        assertThat(page.selected.getObject()).extracting(Invoice::number).containsExactlyInAnyOrder("INV-1", "INV-2");
        assertThat(page.rowQueries).isEqualTo(1);
    }

    // --- Selecting by key ---

    @Test
    void givenRowsSelectedByKey_whenTheFirstAccountIsTicked_thenTheSelectionHoldsItsKey() {
        // given
        AccountsPage page = tester.startPage(AccountsPage.class);

        // when
        browser.tick(rowChecks().get(0), true);

        // then
        assertThat(page.selectedIds.getObject()).containsExactly(1L);
    }

    @Test
    void givenTheFirstAccountSelectedByKey_whenTheRowsRenderAgainAsNewInstances_thenItIsStillTicked() {
        // given
        AccountsPage page = tester.startPage(AccountsPage.class);
        browser.tick(rowChecks().get(0), true);

        // when
        tester.startPage(page);

        // then
        assertThat(tags("aria-label", "Select row")).extracting(box -> box.getAttribute("checked")).containsExactly("checked", null);
    }

    @Test
    void givenAllAccountsSelectedAndOneRenamed_whenTheBulkActionRuns_thenItGetsTheCurrentRowsInTheProvidersOrder() {
        // given
        AccountsPage page = tester.startPage(AccountsPage.class);
        browser.tick(selectAll(), true);
        tester.clickLink(NEXT_PAGE);
        browser.tick(rowChecks().get(0), true);
        page.database.put(2L, "Globex Corp");

        // when
        tester.executeAjaxEvent(BULK_ACTION, "click");

        // then
        assertThat(page.log).containsExactly("archive [ACME, Globex Corp, Initech]");
    }

    @Test
    void givenNoLoaderAndRowsSelectedThatAFilterNowHides_whenTheBulkActionRuns_thenItGetsOnlyTheRowsTheProviderStillReturns() {
        // given: ACME and Globex selected, then Globex filtered out
        AccountsPage page = tester.startPage(AccountsPage.class);
        browser.tick(selectAll(), true);
        page.filter = "AC";
        tester.startPage(page);

        // when
        tester.executeAjaxEvent(BULK_ACTION, "click");

        // then
        assertThat(page.log).containsExactly("archive [ACME]");
    }

    @Test
    void givenRowsSelectedThatAFilterNowHides_whenRendered_thenTheBulkBarStillCountsThem() {
        // given: ACME and Globex selected, then Globex filtered out
        AccountsPage page = tester.startPage(new AccountsPage(true));
        browser.tick(selectAll(), true);
        page.filter = "AC";

        // when
        tester.startPage(page);

        // then
        assertThat(tester.getTagByWicketId("count").getValue()).isEqualTo("2 selected");
    }

    @Test
    void givenALoaderAndRowsSelectedThatAFilterNowHides_whenTheBulkActionRuns_thenItGetsThemAllLoadedByKey() {
        // given: ACME and Globex selected, then Globex filtered out
        AccountsPage page = tester.startPage(new AccountsPage(true));
        browser.tick(selectAll(), true);
        page.filter = "AC";
        tester.startPage(page);

        // when
        tester.executeAjaxEvent(BULK_ACTION, "click");

        // then
        assertThat(page.log).containsExactly("archive [ACME, Globex]");
        assertThat(page.loaded).containsExactlyInAnyOrder(1L, 2L);
    }

    @Test
    void givenALoaderAndANullKeySelected_whenTheBulkActionRuns_thenTheLoaderGetsTheNullKeyToo() {
        // given: such as the id of an entity not saved yet
        AccountsPage page = tester.startPage(new AccountsPage(true));
        browser.tick(rowChecks().get(0), true);
        page.selectedIds.getObject().add(null);

        // when
        tester.executeAjaxEvent(BULK_ACTION, "click");

        // then
        assertThat(page.log).containsExactly("archive [ACME]");
        assertThat(page.loaded).containsExactlyInAnyOrder(1L, null);
    }

    /** The ids of the rows' check boxes on the page shown. */
    private List<String> rowChecks() {
        return tags("aria-label", "Select row").stream().map(box -> box.getAttribute("id")).toList();
    }

    private String selectAll() {
        return tags("aria-label", "Select all rows on this page").get(0).getAttribute("id");
    }

    private List<TagTester> tags(String attribute, String value) {
        return TagTester.createTagsByAttribute(tester.getLastResponseAsString(), attribute, value, false);
    }

    private static class NoInvoices extends SortableDataProvider<Invoice, String> {

        @Override
        public Iterator<? extends Invoice> iterator(long first, long count) {
            return List.<Invoice>of().iterator();
        }

        @Override
        public long size() {
            return 0;
        }

        @Override
        public IModel<Invoice> model(Invoice object) {
            return Model.of(object);
        }
    }
}
