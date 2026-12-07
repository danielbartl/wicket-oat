package dev.jbaby.wicket.oat.components.table;

import dev.jbaby.wicket.oat.components.table.InvoiceTablePage.Invoice;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * OatActionsColumn: a menu of actions for each row, each shown only for the rows it applies to. InvoiceTablePage's
 * rows have Edit, Mark as paid (only while not paid) and Delete (in red); INV-1 is paid, INV-2 overdue.
 */
class OatActionsColumnTest {

    private static final String MARK_INV_2_AS_PAID = "table:table:body:rows:2:cells:8:cell:menu:items:1";

    private final WicketTester tester = new WicketTester();

    @Test
    void givenTwoRows_whenRendered_thenEachHasAnActionsButton() {
        // given: INV-1 and INV-2, on the first page

        // when
        tester.startPage(InvoiceTablePage.class);

        // then
        assertThat(tags("aria-label", "Actions")).hasSize(2).allMatch(button -> "ghost small icon".equals(button.getAttribute("class")));
    }

    @Test
    void givenAPaidAndAnOverdueInvoice_whenRendered_thenOnlyTheOverdueOneCanBeMarkedAsPaidAndDeleteIsRed() {
        // given: INV-1 paid and INV-2 overdue

        // when
        tester.startPage(InvoiceTablePage.class);

        // then
        List<TagTester> items = tags("role", "menuitem");
        assertThat(items).extracting(item -> item.getChild("wicket:id", "label").getValue())
                .containsExactly("Edit", "Delete", "Edit", "Mark as paid", "Delete");
        assertThat(items.get(1).getAttribute("data-variant")).isEqualTo("danger");
    }

    @Test
    void givenAnOverdueInvoice_whenMarkAsPaidIsClicked_thenTheActionRunsForItAndTheMenuCloses() {
        // given
        InvoiceTablePage page = tester.startPage(InvoiceTablePage.class);

        // when
        tester.executeAjaxEvent(MARK_INV_2_AS_PAID, "click");

        // then
        assertThat(page.log).containsExactly("paid INV-2");
        assertThat(tester.getLastResponseAsString()).contains("hidePopover()");
    }

    @Test
    void givenSomeoneElseMarkedTheInvoiceAsPaidAfterTheMenuRendered_whenMarkAsPaidIsClicked_thenTheActionDoesNotRun() {
        // given
        InvoiceTablePage page = tester.startPage(InvoiceTablePage.class);
        markInv2AsPaidElsewhere(page);

        // when
        tester.executeAjaxEvent(MARK_INV_2_AS_PAID, "click");

        // then
        assertThat(page.log).isEmpty();
    }

    @Test
    void givenSomeoneElseMarkedTheInvoiceAsPaidAfterTheMenuRendered_whenMarkAsPaidIsClicked_thenTheMenuIsRenderedAgainWithoutItAndItsButtonFocused() {
        // given
        InvoiceTablePage page = tester.startPage(InvoiceTablePage.class);
        String inv2Actions = tags("aria-label", "Actions").get(1).getAttribute("id");
        markInv2AsPaidElsewhere(page);

        // when
        tester.executeAjaxEvent(MARK_INV_2_AS_PAID, "click");

        // then
        tester.assertComponentOnAjaxResponse("table:table:body:rows:2:cells:8");
        assertThat(tester.getLastResponseAsString()).doesNotContain("Mark as paid").contains("Wicket.Focus.setFocusOnId('" + inv2Actions + "')");
    }

    private static void markInv2AsPaidElsewhere(InvoiceTablePage page) {
        Invoice open = page.invoices.get(1);
        page.invoices.set(1, new Invoice(open.id(), open.number(), open.customer(), InvoiceTablePage.Status.PAID,
                open.total(), open.currency(), open.due(), open.exported()));
    }

    private List<TagTester> tags(String attribute, String value) {
        return TagTester.createTagsByAttribute(tester.getLastResponseAsString(), attribute, value, false);
    }
}
