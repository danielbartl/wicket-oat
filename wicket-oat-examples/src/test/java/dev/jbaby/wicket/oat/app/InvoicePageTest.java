package dev.jbaby.wicket.oat.app;

import org.apache.wicket.protocol.http.WebApplication;
import org.apache.wicket.util.tester.FormTester;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The invoice form: fieldsets laid out on Oat's grid, fields with addons, and amounts in the number format chosen
 * on the form, US English by default.
 */
@SpringBootTest
class InvoicePageTest {

    @Autowired
    private WebApplication wicketApp;

    private WicketTester tester;

    @BeforeEach
    void aTesterForTheExampleApp() {
        tester = new WicketTester(wicketApp);
    }

    @Test
    void givenTheInvoice_whenOpened_thenTheCustomerSectionIsAGridRowWithTheCustomerInHalfOfIt() {
        // given: the page

        // when
        tester.startPage(InvoicePage.class);

        // then
        TagTester section = tester.getTagByWicketId("customerSection");
        assertThat(section.getAttribute("class")).isEqualTo("row");
        assertThat(section.getChild("wicket:id", "legend").getValue()).isEqualTo("Customer");
        assertThat(tester.getTagByWicketId("customer").getAttribute("class")).isEqualTo("col-6");
    }

    @Test
    void givenTheInvoice_whenOpened_thenItsFieldsHaveTheirAddons() {
        // given: a website, a discount, a shipping weight

        // when
        tester.startPage(InvoicePage.class);

        // then
        assertThat(tester.getLastResponseAsString())
                .contains(">https://</label>")
                .contains(">%</label>")
                .contains(">kg</label>");
    }

    @Test
    void givenTheDefaultNumberFormat_whenTheInvoiceIsOpened_thenAmountsAreInUsEnglishWithTheEuroSignFirst() {
        // given: US English, the form's default

        // when
        tester.startPage(InvoicePage.class);

        // then
        assertThat(tester.getLastResponseAsString()).contains("value=\"1,250.00\"");
        assertThat(tester.getTagByWicketId("total").getValue()).isEqualTo("€1,487.50");
    }

    @Test
    void givenGermanNumbersChosenAndAnAmountInThem_whenSaved_thenTheTotalIsInGermanToo() {
        // given
        tester.startPage(InvoicePage.class);
        tester.newFormTester("invoiceForm").select("formLocale:input", 1);   // Deutsch (Deutschland)
        tester.executeAjaxEvent("invoiceForm:formLocale:input", "change");
        FormTester form = tester.newFormTester("invoiceForm");
        form.setValue("customerSection:customerSection_body:customer:input", "ACME GmbH");
        form.setValue("amountsSection:amountsSection_body:netAmount:input", "2.000,00 €");
        form.setValue("amountsSection:amountsSection_body:discount:input", "10");

        // when
        tester.executeAjaxEvent("invoiceForm:submit", "click");

        // then: with a no-break space before the euro sign
        TagTester total = TagTester.createTagByAttribute(tester.getLastResponseAsString(), "wicket:id", "total");
        assertThat(total.getValue()).isEqualTo("2.142,00 €");
    }

    @Test
    void givenTheInvoice_whenOpened_thenItHasAPhoneFieldOfItsOwnWithACountryCode() {
        // given: a custom field of a country code and a number

        // when
        tester.startPage(InvoicePage.class);

        // then
        assertThat(tester.getLastResponseAsString())
                .contains(">Phone</legend>")
                .contains("aria-label=\"Country code\"");
    }

}
