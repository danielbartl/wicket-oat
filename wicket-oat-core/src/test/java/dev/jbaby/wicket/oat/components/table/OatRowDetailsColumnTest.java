package dev.jbaby.wicket.oat.components.table;

import dev.jbaby.wicket.oat.Browser;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * OatRowDetailsColumn: a button in each row showing or hiding the row's details below it, across the columns shown.
 * LinesPage shows "Details of" the product; its first row is "=HYPERLINK("x")". AccountsPage remembers the rows
 * expanded by their ids.
 */
class OatRowDetailsColumnTest {

    private final WicketTester tester = LinesTester.create();
    private final Browser browser = new Browser(tester);

    @Test
    void givenThreeLines_whenRendered_thenEachIsATbodyWithItsDetailsHidden() {
        // given: LinesPage's

        // when
        tester.startPage(LinesPage.class);

        // then
        assertThat(tags("class", "oat-row")).hasSize(3);
        assertThat(tags("aria-expanded", "false")).hasSize(3);
        assertThat(tester.getLastResponseAsString()).doesNotContain("Details of");
    }

    @Test
    void givenDetailsHidden_whenTheFirstRowsButtonIsClicked_thenItsDetailsShowAcrossEveryColumn() {
        // given
        tester.startPage(LinesPage.class);

        // when
        browser.click(firstToggle());

        // then
        assertThat(tester.getLastResponseAsString())
                .contains("Details of =HYPERLINK")
                .contains("aria-expanded=\"true\"")
                .contains("colspan=\"5\"");
    }

    @Test
    void givenTheFirstRowExpanded_whenThePageRendersAgain_thenItsDetailsStillShow() {
        // given
        LinesPage page = tester.startPage(LinesPage.class);
        browser.click(firstToggle());

        // when
        tester.startPage(page);

        // then
        assertThat(tester.getLastResponseAsString()).contains("Details of =HYPERLINK");
    }

    @Test
    void givenTheFirstRowExpandedAndRenderedAgain_whenItsButtonIsClicked_thenItsDetailsHide() {
        // given
        LinesPage page = tester.startPage(LinesPage.class);
        browser.click(firstToggle());
        tester.startPage(page);

        // when
        browser.click(firstToggle());

        // then
        assertThat(tester.getLastResponseAsString()).doesNotContain("Details of");
    }

    @Test
    void givenThePriceColumnHidden_whenTheFirstRowIsExpanded_thenItsDetailsSpanTheFourColumnsShown() {
        // given
        LinesPage page = tester.startPage(LinesPage.class);
        browser.tick(tags("type", "checkbox").get(2).getAttribute("id"), false);
        tester.startPage(page);

        // when
        browser.click(firstToggle());

        // then
        assertThat(tester.getLastResponseAsString()).contains("colspan=\"4\"");
    }

    @Test
    void givenLinesSortedByProduct_whenSortedAgain_thenTheyAreInTheOppositeOrderStillEachInItsTbody() {
        // given
        tester.startPage(LinesPage.class);

        // when
        browser.click(tags("wicket:id", "orderByLink").get(0).getAttribute("id"));

        // then
        assertThat(tags("class", "oat-row").get(0).getValue()).contains("Widget");
    }

    @Test
    void givenRowsExpandedByKey_whenTheFirstAccountsButtonIsClicked_thenTheExpandedRowsHoldItsKey() {
        // given
        AccountsPage page = tester.startPage(AccountsPage.class);

        // when
        browser.click(firstToggle());

        // then
        assertThat(page.expandedIds.getObject()).containsExactly(1L);
    }

    @Test
    void givenTheFirstAccountExpandedByKey_whenTheRowsRenderAgainAsNewInstances_thenItStaysExpanded() {
        // given
        AccountsPage page = tester.startPage(AccountsPage.class);
        browser.click(firstToggle());

        // when
        tester.startPage(page);

        // then
        assertThat(tester.getLastResponseAsString()).contains("Details of ACME").doesNotContain("Details of Globex");
    }

    private String firstToggle() {
        return tags("wicket:id", "toggle").get(0).getAttribute("id");
    }

    private List<TagTester> tags(String attribute, String value) {
        return TagTester.createTagsByAttribute(tester.getLastResponseAsString(), attribute, value, false);
    }
}
