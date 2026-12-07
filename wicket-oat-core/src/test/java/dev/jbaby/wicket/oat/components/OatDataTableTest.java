package dev.jbaby.wicket.oat.components;

import dev.jbaby.wicket.oat.Browser;
import dev.jbaby.wicket.oat.components.table.InvoiceTablePage;
import org.apache.wicket.extensions.markup.html.repeater.data.table.IColumn;
import org.apache.wicket.extensions.markup.html.repeater.data.table.PropertyColumn;
import org.apache.wicket.extensions.markup.html.repeater.util.SortableDataProvider;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * OatDataTable: a Wicket DataTable in Oat's table style, with an empty state of your own, headers that sort and a
 * navigator that pages over Ajax, and a toolbar above it. InvoiceTablePage has INV-1 (ACME) and INV-2 (Globex) on its
 * first page, INV-3 (Initech) on its second, sortable by number.
 */
class OatDataTableTest {

    private static final String NEXT_PAGE = "table:table:bottomToolbars:toolbars:2:span:navigator:next";

    private final WicketTester tester = new WicketTester();
    private final Browser browser = new Browser(tester);

    @Test
    void givenRows_whenRendered_thenTheTableShowsAHeaderAndARowForEach() {
        // given
        OatDataTable<Person, String> table = tableOf(List.of(new Person("A"), new Person("B")), 1);

        // when
        tester.startComponentInPage(table);

        // then
        assertThat(textsOf("th")).anyMatch(header -> header.contains("Name"));
        assertThat(textsOf("td")).containsExactly("A", "B");
    }

    @Test
    void givenNoRowsAndAnEmptyState_whenRendered_thenTheEmptyStateShowsInsteadOfWicketsText() {
        // given
        OatDataTable<Person, String> table = tableOf(List.of(), 1).setEmptyState(id -> new OatEmptyState(id, "No users found"));

        // when
        tester.startComponentInPage(table);

        // then
        assertThat(tester.getLastResponseAsString()).contains("No users found").doesNotContain("No Records Found");
    }

    @Test
    void givenRowsAndAnEmptyState_whenRendered_thenTheEmptyStateIsLeftOut() {
        // given
        OatDataTable<Person, String> table = tableOf(List.of(new Person("A")), 1).setEmptyState(id -> new OatEmptyState(id, "No users found"));

        // when
        tester.startComponentInPage(table);

        // then
        assertThat(tester.getLastResponseAsString()).doesNotContain("No users found");
    }

    @Test
    void givenAnEmptyStateSetTwice_whenRendered_thenOnlyTheSecondShows() {
        // given
        OatDataTable<Person, String> table = tableOf(List.of(), 1)
                .setEmptyState(id -> new OatEmptyState(id, "First"))
                .setEmptyState(id -> new OatEmptyState(id, "Second"));

        // when
        tester.startComponentInPage(table);

        // then
        assertThat(tester.getLastResponseAsString()).contains("Second").doesNotContain("First");
    }

    @Test
    void givenTwoColumns_whenRenderedWithoutRows_thenTheEmptyStateSpansBoth() {
        // given
        OatDataTable<Person, String> table = tableOf(List.of(), 2).setEmptyState(id -> new OatEmptyState(id, "No users found"));

        // when
        tester.startComponentInPage(table);

        // then
        TagTester cell = emptyStateCell();
        assertThat(cell.getAttribute("colspan")).isEqualTo("2");
        assertThat(cell.getValue()).contains("No users found");
    }

    @Test
    void givenTwoColumnsOneHiddenByTheUser_whenRenderedWithoutRows_thenTheEmptyStateSpansTheOneShown() {
        // given
        OatDataTable<Person, String> table = tableOf(List.of(), 2).setEmptyState(id -> new OatEmptyState(id, "No users found"));
        table.setColumnVisible(1, false);

        // when
        tester.startComponentInPage(table);

        // then
        assertThat(emptyStateCell().getAttribute("colspan")).isEqualTo("1");
    }

    @Test
    void givenEveryColumnHidden_whenRenderedWithoutRows_thenTheEmptyStateStillSpansOneColumn() {
        // given
        OatDataTable<Person, String> table = tableOf(List.of(), 2).setEmptyState(id -> new OatEmptyState(id, "No users found"));
        table.setColumnVisible(1, false);
        table.setColumnVisible(0, false);

        // when
        tester.startComponentInPage(table);

        // then
        assertThat(emptyStateCell().getAttribute("colspan")).isEqualTo("1");
    }

    @Test
    void givenAnEmptyStateWithAnotherIdThanItIsGiven_whenSet_thenItIsRejectedNamingThatId() {
        // given
        OatDataTable<Person, String> table = tableOf(List.of(), 1);

        // when
        Throwable thrown = catchThrowable(() -> table.setEmptyState(id -> new OatEmptyState("placeholder", "No users found")));

        // then
        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("\"placeholder\"");
    }

    @Test
    void givenMoreRowsThanFitOnAPage_whenRendered_thenItHasAnAjaxNavigatorMarkingTheCurrentPage() {
        // given
        OatDataTable<String, String> table = new OatDataTable<>("table",
                List.of(new PropertyColumn<>(Model.of("Value"), "toString")), new OatPagingNavigatorTest.RowsProvider(25), 10);

        // when
        tester.startComponentInPage(table);

        // then
        TagTester next = TagTester.createTagByAttribute(tester.getLastResponseAsString(), "wicket:id", "next");
        assertThat(tester.getLastResponseAsString()).contains("aria-label=\"Pagination\"").contains("aria-current=\"page\"");
        assertThat(tester.getLastResponse().getDocument()).contains("\"c\":\"" + next.getAttribute("id") + "\"");
    }

    // --- Sorting ---

    @Test
    void givenNoSortOrder_whenRendered_thenNoHeaderIsMarkedSorted() {
        // given: InvoiceTablePage's

        // when
        tester.startPage(InvoiceTablePage.class);

        // then
        assertThat(tags("aria-sort", "ascending")).isEmpty();
        assertThat(tags("aria-sort", "descending")).isEmpty();
    }

    @Test
    void givenNoSortOrder_whenTheNumberHeaderIsClicked_thenItIsMarkedSortedAscendingForScreenReaders() {
        // given
        tester.startPage(InvoiceTablePage.class);

        // when
        browser.click(sortByNumber());

        // then
        assertThat(tags("aria-sort", "ascending")).hasSize(1);
        assertThat(tags("aria-sort", "ascending").get(0).getAttribute("class")).contains("wicket_orderUp");
    }

    @Test
    void givenSortedByNumberAscending_whenItsHeaderIsClickedAgain_thenItIsMarkedSortedDescending() {
        // given
        tester.startPage(InvoiceTablePage.class);
        browser.click(sortByNumber());

        // when
        browser.click(sortByNumber());

        // then
        assertThat(tags("aria-sort", "descending")).hasSize(1);
    }

    // --- Paging ---

    @Test
    void givenThreeRowsTwoToAPage_whenRendered_thenTheNavigatorHasTwoPagesTheFirstCurrent() {
        // given: InvoiceTablePage's

        // when
        tester.startPage(InvoiceTablePage.class);

        // then
        assertThat(tags("wicket:id", "pageNumber")).extracting(TagTester::getValue).containsExactly("1", "2");
        assertThat(currentPage()).isEqualTo("1");
    }

    @Test
    void givenTheFirstPage_whenNextIsClicked_thenTheTableIsRenderedAgainOverAjaxOnTheSecond() {
        // given
        tester.startPage(InvoiceTablePage.class);

        // when
        tester.clickLink(NEXT_PAGE);

        // then
        tester.assertComponentOnAjaxResponse("table:table");
        assertThat(currentPage()).isEqualTo("2");
        assertThat(tester.getLastResponseAsString()).contains("Initech");
    }

    @Test
    void givenTheSecondPage_whenSortedByNumber_thenTheTableIsRenderedAgainOverAjaxOnTheFirst() {
        // given: a new sort order starts on the first page
        tester.startPage(InvoiceTablePage.class);
        tester.clickLink(NEXT_PAGE);

        // when
        browser.click(sortByNumber());

        // then
        tester.assertComponentOnAjaxResponse("table:table");
        assertThat(currentPage()).isEqualTo("1");
    }

    @Test
    void givenTheSecondPageSetInJava_whenRendered_thenItShowsTheThirdRow() {
        // given
        InvoiceTablePage page = new InvoiceTablePage();
        page.table.setCurrentPage(1);

        // when
        tester.startPage(page);

        // then
        assertThat(currentPage()).isEqualTo("2");
        assertThat(tester.getLastResponseAsString()).contains("Initech").doesNotContain("ACME");
    }

    @Test
    void givenThreeRowsToAPageSetInJava_whenRendered_thenAllThreeShowOnOnePage() {
        // given
        InvoiceTablePage page = new InvoiceTablePage();
        page.table.setItemsPerPage(3);

        // when
        tester.startPage(page);

        // then
        assertThat(tester.getLastResponseAsString()).contains("ACME").contains("Globex").contains("Initech");
        assertThat(tags("wicket:id", "pageNumber")).hasSizeLessThan(2);
    }

    // --- Toolbar ---

    @Test
    void givenAToolbar_whenRendered_thenItShowsAboveTheTable() {
        // given: InvoiceTablePage's, a "Toolbar" label

        // when
        tester.startPage(InvoiceTablePage.class);

        // then
        String html = tester.getLastResponseAsString();
        assertThat(tester.getTagByWicketId("toolbar").getValue()).isEqualTo("Toolbar");
        assertThat(html.indexOf("wicket:id=\"toolbar\"")).isLessThan(html.indexOf("<table"));
    }

    @Test
    void givenAToolbarWithAnotherIdThanItIsGiven_whenSet_thenItIsRejected() {
        // given
        OatDataTable<InvoiceTablePage.Invoice, String> table = new InvoiceTablePage().table;

        // when
        Throwable thrown = catchThrowable(() -> table.setToolbar(id -> new Label("x")));

        // then
        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void givenATable_whenRendered_thenItHasAnIdSoAnAjaxRequestCanUpdateIt() {
        // given: InvoiceTablePage's

        // when
        tester.startPage(InvoiceTablePage.class);

        // then
        assertThat(tester.getTagByWicketId("table").getAttribute("id")).isNotBlank();
    }

    private List<TagTester> tags(String attribute, String value) {
        return TagTester.createTagsByAttribute(tester.getLastResponseAsString(), attribute, value, false);
    }

    /** The id of the Number header's link, the first that sorts. */
    private String sortByNumber() {
        return tags("wicket:id", "orderByLink").get(0).getAttribute("id");
    }

    /** The number of the page the navigator marks as the current one. */
    private String currentPage() {
        return tags("aria-current", "page").get(0).getChild("wicket:id", "pageNumber").getValue();
    }

    private List<String> textsOf(String tagName) {
        return TagTester.createTags(tester.getLastResponseAsString(), tag -> tag.getName().equals(tagName), false).stream()
                .map(tag -> tag.getValue().replaceAll("<[^>]+>", "").strip())
                .toList();
    }

    private TagTester emptyStateCell() {
        return TagTester.createTagByAttribute(tester.getLastResponseAsString(), "class", "norecords-td");
    }

    private static OatDataTable<Person, String> tableOf(List<Person> people, int columnCount) {
        SortableDataProvider<Person, String> provider = new SortableDataProvider<>() {
            @Override
            public Iterator<? extends Person> iterator(long first, long count) {
                return people.iterator();
            }

            @Override
            public long size() {
                return people.size();
            }

            @Override
            public IModel<Person> model(Person person) {
                return Model.of(person);
            }
        };
        List<IColumn<Person, String>> columns = new ArrayList<>();
        for (int i = 0; i < columnCount; i++) {
            columns.add(new PropertyColumn<>(Model.of(i == 0 ? "Name" : "Name " + (i + 1)), "name", "name"));
        }
        return new OatDataTable<>("table", columns, provider, 10);
    }

    public static class Person implements Serializable {
        private final String name;

        public Person(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }
}
