package dev.jbaby.wicket.oat.app;

import org.apache.wicket.protocol.http.WebApplication;
import org.apache.wicket.util.tester.FormTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

/** The order wizard, in US English: the customer and delivery, then the items, then a review to place the order. */
@SpringBootTest
class OrderWizardPageTest {

    @Autowired
    private WebApplication wicketApp;

    private WicketTester tester;

    @BeforeEach
    void aTesterForTheExampleAppInUsEnglish() {
        tester = new WicketTester(wicketApp);
        tester.getSession().setLocale(Locale.US);
    }

    @Test
    void givenACustomerAndADeliveryWeek_whenNext_thenTheItemsStepAsksForTheQuantity() {
        // given
        tester.startPage(OrderWizardPage.class);
        customerAndDelivery();

        // when
        tester.executeAjaxEvent("wizard:form:next", "click");

        // then
        assertThat(tester.getLastResponseAsString()).contains("name=\"body:quantity:input\"");
    }

    @Test
    void givenThreeItemsAtTwelveFifty_whenNext_thenTheReviewShowsTheCustomersCityTheDeliveryWeekAndTheTotal() {
        // given
        tester.startPage(OrderWizardPage.class);
        customerAndDelivery();
        tester.executeAjaxEvent("wizard:form:next", "click");
        threeItemsAtTwelveFifty();

        // when
        tester.executeAjaxEvent("wizard:form:next", "click");

        // then
        assertThat(tester.getLastResponseAsString())
                .contains("Globex, Berlin")
                .contains("Nov 2, 2026 – Nov 6, 2026")
                .contains("€37.50");
    }

    @Test
    void givenTheReview_whenFinished_thenTheOrderIsPlacedForTheCustomer() {
        // given
        tester.startPage(OrderWizardPage.class);
        customerAndDelivery();
        tester.executeAjaxEvent("wizard:form:next", "click");
        threeItemsAtTwelveFifty();
        tester.executeAjaxEvent("wizard:form:next", "click");

        // when
        tester.executeAjaxEvent("wizard:form:finish", "click");

        // then
        assertThat(tester.getLastResponseAsString()).contains("Order placed for Globex.");
    }


    @Test
    void givenTheFirstStep_whenTheWizardIsOpened_thenItAsksWhichColleaguesToNotify() {
        // given: a new order

        // when
        tester.startPage(OrderWizardPage.class);

        // then
        assertThat(tester.getLastResponseAsString()).contains(">Notify</legend>").contains("aria-label=\"Notify\"");
    }

    private void customerAndDelivery() {
        FormTester form = tester.newFormTester("wizard:form");
        form.setValue("body:customer:input", "Globex");
        form.setValue("body:delivery:input:from", "2026-11-02");
        form.setValue("body:delivery:input:to", "2026-11-06");
    }

    private void threeItemsAtTwelveFifty() {
        FormTester form = tester.newFormTester("wizard:form");
        form.setValue("body:quantity:input", "3");
        form.setValue("body:unitPrice:input", "12.50");
    }
}
