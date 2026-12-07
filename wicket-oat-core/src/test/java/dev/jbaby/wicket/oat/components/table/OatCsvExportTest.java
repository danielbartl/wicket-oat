package dev.jbaby.wicket.oat.components.table;

import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * OatCsvExport: a table's rows as a CSV file, every row in the table's order, with a byte order mark so spreadsheets
 * read it as UTF-8, quoted where needed and with formulas defused. LinesPage exports lines.csv.
 */
class OatCsvExportTest {

    private final WicketTester tester = LinesTester.create();

    @Test
    void givenLinesWithACommaAFormulaAndEmptyValues_whenWrittenAsCsv_thenEveryLineIsThereSortedQuotedAndSafe() throws IOException {
        // given
        LinesPage page = tester.startPage(LinesPage.class);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // when
        OatCsvExport.write(page.table.getTable().getDataProvider(), page.table.getTable().getColumns(), Locale.US, out);

        // then: the formula starts with a ' so a spreadsheet doesn't run it
        assertThat(out.toString(StandardCharsets.UTF_8)).isEqualTo("\ufeffProduct,Quantity,Price,Added\r\n"
                + "\"'=HYPERLINK(\"\"x\"\")\",1,-5,2026-10-02\r\n"
                + "Gadget,,1234.5,\r\n"
                + "\"Widget, large\",2,19.90,2026-10-01\r\n");
    }

    @Test
    void givenACsvExport_whenItsButtonIsClicked_thenTheFileIsDownloaded() {
        // given
        tester.startPage(LinesPage.class);

        // when
        tester.clickLink("table:tools:export");

        // then
        assertThat(tester.getLastResponse().getHeader("Content-Disposition")).contains("attachment").contains("lines.csv");
        assertThat(tester.getLastResponse().getContentType()).startsWith("text/csv");
        assertThat(tester.getLastResponse().getDocument()).contains("Gadget,,1234.5,");
    }
}
