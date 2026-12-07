package dev.jbaby.wicket.oat.app;

import dev.jbaby.wicket.oat.Browser;
import org.apache.wicket.protocol.http.WebApplication;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The accounts page, in US English: a tree of customers, collapsed, and a chart of accounts with its groups open,
 * each group's balance the sum of its accounts.
 */
@SpringBootTest
class AccountsPageTest {

    @Autowired
    private WebApplication wicketApp;

    private WicketTester tester;

    @BeforeEach
    void aTesterForTheExampleAppInUsEnglish() {
        tester = new WicketTester(wicketApp);
        tester.getSession().setLocale(Locale.US);
    }

    @Test
    void givenTheCustomersTree_whenOpened_thenItIsCollapsedSoGlobexIsNotShown() {
        // given: the page

        // when
        tester.startPage(AccountsPage.class);

        // then
        assertThat(tester.getLastResponseAsString()).contains(">Customers<").doesNotContain(">Globex<");
    }

    @Test
    void givenTheChartOfAccounts_whenOpened_thenItsGroupsAreOpenWithEachGroupsBalanceTheSumOfItsAccounts() {
        // given: Bank accounts, 48,210.35 + 120,000.00

        // when
        tester.startPage(AccountsPage.class);

        // then
        assertThat(tester.getLastResponseAsString()).contains(">Bank accounts<").contains("€168,210.35");
    }

    @Test
    void givenTheCollapsedCustomersTree_whenCustomersIsExpanded_thenGlobexIsShown() {
        // given
        tester.startPage(AccountsPage.class);
        String expandCustomers = TagTester.createTagByAttribute(tester.getLastResponseAsString(), "aria-label", "Expand Customers").getAttribute("id");

        // when
        new Browser(tester).click(expandCustomers);

        // then
        assertThat(tester.getLastResponseAsString()).contains(">Globex<");
    }
}
