package dev.jbaby.wicket.oat.app;

import org.apache.wicket.protocol.http.WebApplication;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The tabs demo: Account, Password and Notifications.
 */
@SpringBootTest
class TabsPageTest {

    @Autowired
    private WebApplication wicketApp;

    private WicketTester tester;

    @BeforeEach
    void aTesterForTheExampleApp() {
        tester = new WicketTester(wicketApp);
    }

    @Test
    void givenTheTabsDemo_whenOpened_thenItHasThreeTabsWithAPanelEach() {
        // given: the page

        // when
        tester.startPage(TabsPage.class);

        // then
        assertThat(TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "wicket:id", "tabLabel", false)).extracting(TagTester::getValue)
                .containsExactly("Account", "Password", "Notifications");
        assertThat(TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "wicket:id", "panelContent", false)).extracting(TagTester::getValue)
                .containsExactly("Manage your account information here.", "Change your password here.", "Configure your notification preferences.");
    }

}
