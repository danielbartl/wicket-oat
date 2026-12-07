package dev.jbaby.wicket.oat.app;

import org.apache.wicket.protocol.http.WebApplication;
import org.apache.wicket.util.tester.FormTester;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;

/**
 * The customer page of ACME GmbH, in US English: a page header with a quick note, stats, and the customer's
 * details as a description list.
 */
@SpringBootTest
class CustomerPageTest {

    private static final String NOTE_FORM = "pageHeader:pageHeader_body:quickNote:popover:content:noteForm";

    @Autowired
    private WebApplication wicketApp;

    private WicketTester tester;

    @BeforeEach
    void aTesterForTheExampleAppInUsEnglish() {
        tester = new WicketTester(wicketApp);
        tester.getSession().setLocale(Locale.US);
    }

    @Test
    void givenACustomer_whenTheirPageIsOpened_thenTheHeaderAndStatsShowTheirNameRevenueAndOrders() {
        // given: ACME GmbH

        // when
        tester.startPage(CustomerPage.class);

        // then
        assertThat(tester.getTagByWicketId("title").getValue()).isEqualTo("ACME GmbH");
        assertThat(tester.getTagByWicketId("revenue").getChild("wicket:id", "value").getValue()).isEqualTo("€128,400");
        assertThat(tester.getTagByWicketId("orders").getChild("wicket:id", "value").getValue()).isEqualTo("1,270");
    }

    @Test
    void givenACustomerWithoutNotes_whenTheirPageIsOpened_thenTheDetailsListTheirAccountManagerAndADashForTheNotes() {
        // given: ACME GmbH, managed by Jordan Lee, without notes

        // when
        tester.startPage(CustomerPage.class);

        // then
        assertThat(details())
                .contains(entry("Account manager", "Jordan Lee"))
                .contains(entry("Notes", "—"));
    }

    @Test
    void givenTheQuickNote_whenOpened_thenItsTypeSuggestsCallMeetingEmailAndComplaint() {
        // given: the page

        // when
        tester.startPage(CustomerPage.class);

        // then
        TagTester suggestions = tester.getTagByWicketId("suggestions");
        assertThat(TagTester.createTagsByAttribute(suggestions.getMarkup(), "wicket:id", "option", false))
                .extracting(option -> option.getAttribute("value"))
                .containsExactly("Call", "Meeting", "Email", "Complaint");
    }

    @Test
    void givenAQuickNoteTypedIn_whenSaved_thenTheResponseSaysSoAndClosesThePopover() {
        // given
        tester.startPage(CustomerPage.class);
        FormTester form = tester.newFormTester(NOTE_FORM);
        form.setValue("type:input", "Call");
        form.setValue("text:input", "Asked about the Q3 invoice.");

        // when
        tester.executeAjaxEvent(NOTE_FORM + ":saveNote", "click");

        // then
        assertThat(tester.getLastResponseAsString()).contains("Note saved (Call).").contains("hidePopover()");
    }


    @Test
    void givenTheQuickNote_whenOpened_thenItHasAnAssigneeFieldThatSuggestsColleaguesAboveThePopover() {
        // given: the page

        // when
        tester.startPage(CustomerPage.class);

        // then: the library's script shows the suggestions above the popover; resource names are versioned
        assertThat(tester.getLastResponseAsString())
                .contains(">Assign to</label>")
                .contains("OatAppLayout/wicket-oat");
    }

    /** The customer's details, term to value. */
    private Map<String, String> details() {
        String list = tester.getTagByWicketId("details").getMarkup();
        Map<String, String> details = new LinkedHashMap<>();
        Matcher item = Pattern.compile("<dt wicket:id=\"term\">([^<]*)</dt><dd><span[^>]*>([^<]*)</span></dd>").matcher(list);
        while (item.find()) {
            details.put(item.group(1), item.group(2));
        }
        return details;
    }
}
