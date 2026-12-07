package dev.jbaby.wicket.oat.components.table;

import dev.jbaby.wicket.oat.components.table.InvoiceTablePage.Invoice;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * OatNumberColumn: a number, or an amount in its row's currency, written in the user's language and aligned right.
 * InvoiceTablePage's totals are €1,234.50 (INV-1), $99.00 (INV-2) and none (INV-3, on the second page).
 */
class OatNumberColumnTest {

    private final WicketTester tester = new WicketTester();

    @BeforeEach
    void inAmericanEnglish() {
        tester.getSession().setLocale(Locale.US);
    }

    @Test
    void givenAnAmericanUser_whenRendered_thenTheAmountsAreWrittenTheAmericanWay() {
        // given: Locale.US

        // when
        tester.startPage(InvoiceTablePage.class);

        // then
        assertThat(tester.getLastResponseAsString()).contains("€1,234.50").contains("$99.00");
    }

    @Test
    void givenAGermanUser_whenRendered_thenTheAmountsAreWrittenTheGermanWay() {
        // given
        tester.getSession().setLocale(Locale.GERMANY);

        // when
        tester.startPage(InvoiceTablePage.class);

        // then: with a no-break space before the symbol
        assertThat(tester.getLastResponseAsString()).contains("1.234,50\u00a0€").contains("99,00\u00a0$");
    }

    @Test
    void givenAmounts_whenRendered_thenTheirHeaderAndCellsAreAlignedRight() {
        // given: the Total column, the fifth

        // when
        tester.startPage(InvoiceTablePage.class);

        // then
        TagTester header = tags("scope", "col").get(4);
        assertThat(header.getAttribute("class")).contains("align-right");
        assertThat(tags("class", "align-right")).extracting(TagTester::getValue)
                .anyMatch(cell -> cell.contains("€1,234.50"))
                .anyMatch(cell -> cell.contains("$99.00"));
    }

    @Test
    void givenNoAmount_whenRendered_thenTheCellIsEmpty() {
        // given: INV-3, whose total is in yen, has none
        tester.startPage(InvoiceTablePage.class);

        // when
        tester.clickLink("table:table:bottomToolbars:toolbars:2:span:navigator:next");

        // then
        assertThat(tester.getLastResponseAsString()).contains("Initech").doesNotContain("¥");
    }

    @Test
    void givenANumberColumn_whenAtLeastTwoButAtMostOneDecimalsAreSet_thenItIsRejected() {
        // given
        OatNumberColumn<Invoice, String> total = new OatNumberColumn<>(Model.of("Total"), Invoice::total);

        // when
        Throwable thrown = catchThrowable(() -> total.setFractionDigits(2, 1));

        // then
        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }

    private List<TagTester> tags(String attribute, String value) {
        return TagTester.createTagsByAttribute(tester.getLastResponseAsString(), attribute, value, false);
    }
}
