package dev.jbaby.wicket.oat.components.table;

import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** OatBooleanColumn: yes or no as a read-only check box. InvoiceTablePage's INV-1 was exported, INV-2 not, INV-3 unknown. */
class OatBooleanColumnTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenAnExportedAndANotExportedInvoice_whenRendered_thenEachHasADisabledCheckBoxNamedByTheColumnTickedOrNot() {
        // given: INV-1 and INV-2, on the first page

        // when
        tester.startPage(InvoiceTablePage.class);

        // then
        List<TagTester> boxes = readOnlyBoxes();
        assertThat(boxes).extracting(box -> box.getAttribute("checked")).containsExactly("checked", null);
        assertThat(boxes).allMatch(box -> box.getAttribute("disabled") != null && "Exported".equals(box.getAttribute("aria-label")));
    }

    @Test
    void givenAnInvoiceNotKnownToBeExported_whenItsPageRenders_thenItHasNoCheckBox() {
        // given: INV-3, on the second page
        tester.startPage(InvoiceTablePage.class);

        // when
        tester.clickLink("table:table:bottomToolbars:toolbars:2:span:navigator:next");

        // then
        assertThat(tester.getLastResponseAsString()).contains("Initech");
        assertThat(readOnlyBoxes()).isEmpty();
    }

    private List<TagTester> readOnlyBoxes() {
        return TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "class", "oat-readonly", false);
    }
}
