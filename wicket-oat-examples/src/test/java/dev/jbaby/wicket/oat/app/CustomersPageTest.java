package dev.jbaby.wicket.oat.app;

import org.apache.wicket.protocol.http.WebApplication;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The customers page, in US English: a master list of customers and the chosen one's details beside it, where
 * notes can be added.
 */
@SpringBootTest
class CustomersPageTest {
    private static final String NOTE_FORM = "customers:detailArea:detail:addNote:form";

    @Autowired
    private WebApplication wicketApp;

    private WicketTester tester;

    @BeforeEach
    void aTesterForTheExampleAppInUsEnglish() {
        tester = new WicketTester(wicketApp);
        tester.getSession().setLocale(Locale.US);
    }

    @Test
    void givenNoCustomerChosen_whenTheCustomersAreOpened_thenTheDetailsAskToSelectOne() {
        // given: the page

        // when
        tester.startPage(CustomersPage.class);

        // then
        assertThat(tester.getLastResponseAsString()).contains("Select an item to see its details.");
    }

    @Test
    void givenTheCustomers_whenAcmeIsChosen_thenItsBillingEmailAndNotesAreShown() {
        // given
        tester.startPage(CustomersPage.class);

        // when
        tester.clickLink("customers:master:customer:0:link");

        // then
        assertThat(tester.getLastResponseAsString())
                .contains("billing@acme.example")
                .contains("Asked for the Q3 invoices");
    }

    @Test
    void givenAcmeChosen_whenANoteIsAdded_thenItIsShownWithTheOthers() {
        // given
        tester.startPage(CustomersPage.class);
        tester.clickLink("customers:master:customer:0:link");
        tester.newFormTester(NOTE_FORM).setValue("text", "Called about the overdue invoice.");

        // when
        tester.executeAjaxEvent(NOTE_FORM + ":send", "click");

        // then
        assertThat(tester.getLastResponseAsString()).contains("Called about the overdue invoice.");
    }

    @Test
    void givenANoteAddedToAcme_whenGlobexIsChosen_thenGlobexsDetailsAreShownWithoutAcmesNote() {
        // given
        tester.startPage(CustomersPage.class);
        tester.clickLink("customers:master:customer:0:link");
        tester.newFormTester(NOTE_FORM).setValue("text", "Called about the overdue invoice.");
        tester.executeAjaxEvent(NOTE_FORM + ":send", "click");

        // when
        tester.clickLink("customers:master:customer:1:link");

        // then
        assertThat(tester.getLastResponseAsString())
                .contains("ap@globex.example")
                .doesNotContain("Called about the overdue invoice.");
    }
}
