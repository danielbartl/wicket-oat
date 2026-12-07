package dev.jbaby.wicket.oat.app;

import org.apache.wicket.protocol.http.WebApplication;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

/**
 * The alert demo: a success and an error alert, and a label made an alert by AlertBehavior.
 */
@SpringBootTest
class AlertPageTest {

    @Autowired
    private WebApplication wicketApp;

    private WicketTester tester;

    @BeforeEach
    void aTesterForTheExampleApp() {
        tester = new WicketTester(wicketApp);
    }

    @Test
    void givenTheAlertDemo_whenOpened_thenItsAlertsAreAlertsInTheirVariants() {
        // given: the page

        // when
        tester.startPage(AlertPage.class);

        // then
        assertThat(Stream.of("successAlert", "errorAlert", "customBehaviorAlert").map(tester::getTagByWicketId))
                .extracting(alert -> alert.getAttribute("role"), alert -> alert.getAttribute("data-variant"))
                .containsExactly(tuple("alert", "success"), tuple("alert", "danger"), tuple("alert", "success"));
    }

}
