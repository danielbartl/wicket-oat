package dev.jbaby.wicket.oat.components.table;

import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** OatBadgeColumn: a value as a badge, colored by its row. InvoiceTablePage colors paid green and overdue red. */
class OatBadgeColumnTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenAPaidAndAnOverdueInvoice_whenRendered_thenTheirStatusesAreBadgesInTheirRowsColors() {
        // given: INV-1 paid and INV-2 overdue, on the first page

        // when
        tester.startPage(InvoiceTablePage.class);

        // then
        List<TagTester> badges = TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "class", "badge", false);
        assertThat(badges).extracting(TagTester::getValue).containsExactly("PAID", "OVERDUE");
        assertThat(badges).extracting(badge -> badge.getAttribute("data-variant")).containsExactly("success", "danger");
    }
}
