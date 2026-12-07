package dev.jbaby.wicket.oat.components.table;

import dev.jbaby.wicket.oat.Browser;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** The column chooser of OatDataTable: a check box for each column, showing or hiding it. LinesPage has one. */
class OatColumnChooserTest {

    private final WicketTester tester = LinesTester.create();
    private final Browser browser = new Browser(tester);

    @Test
    void givenAColumnChooser_whenRendered_thenItListsTheColumnsWithAHeader() {
        // given: LinesPage's; the details column has no header

        // when
        tester.startPage(LinesPage.class);

        // then
        assertThat(TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "wicket:id", "name", false))
                .extracting(TagTester::getValue).containsExactly("Product", "Quantity", "Price", "Added");
        assertThat(columnChecks()).allMatch(box -> "checked".equals(box.getAttribute("checked")));
    }

    @Test
    void givenThePriceColumnUnticked_whenThePageRenders_thenItsHeaderAndEveryCellAreHidden() {
        // given
        LinesPage page = tester.startPage(LinesPage.class);
        browser.tick(columnChecks().get(2).getAttribute("id"), false);

        // when
        tester.startPage(page);

        // then: the header and three cells
        assertThat(tester.getLastResponseAsString().split("oat-column-hidden", -1).length - 1).isEqualTo(4);
    }

    private List<TagTester> columnChecks() {
        return TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "type", "checkbox", false);
    }
}
