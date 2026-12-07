package dev.jbaby.wicket.oat.components.table;

import dev.jbaby.wicket.oat.Browser;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * OatLinkColumn: a value as a link, to a page or running an action. InvoiceTablePage's numbers link to the
 * invoice's page and its customers log a click.
 */
class OatLinkColumnTest {

    private final WicketTester tester = new WicketTester();
    private final Browser browser = new Browser(tester);

    @Test
    void givenALinkToAPage_whenRendered_thenEachValueLinksToItsRowsPage() {
        // given: the Number column

        // when
        tester.startPage(InvoiceTablePage.class);

        // then
        TagTester number = links().get(0);
        assertThat(number.getName()).isEqualTo("a");
        assertThat(number.getAttribute("href")).contains("id=1");
    }

    @Test
    void givenALinkRunningAnAction_whenTheSecondRowsIsClicked_thenTheActionGetsThatRow() {
        // given: the Customer column, whose links come second in each row
        InvoiceTablePage page = tester.startPage(InvoiceTablePage.class);
        String globex = links().get(3).getAttribute("id");

        // when
        browser.click(globex);

        // then
        assertThat(page.log).containsExactly("customer Globex");
    }

    private List<TagTester> links() {
        return TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "wicket:id", "link", false);
    }
}
