package dev.jbaby.wicket.oat;

import dev.jbaby.wicket.oat.app.HomePage;
import org.apache.wicket.protocol.http.WebApplication;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

/** The example app: a Spring Boot application whose Wicket application opens on the home page. */
@SpringBootTest
class WicketOatApplicationTest {

    @Autowired
    private WebApplication wicketApp;

    @Test
    void givenTheSpringContext_whenTheWicketApplicationsHomePageIsOpened_thenItIsTheHomePageSayingWicketIsRunning() {
        // given
        WicketTester tester = new WicketTester(wicketApp);

        // when
        tester.startPage(wicketApp.getHomePage());

        // then
        assertThat(wicketApp.getHomePage()).isEqualTo(HomePage.class);
        assertThat(tester.getTagByWicketId("message").getValue()).isEqualTo("Wicket is running!");
        tester.destroy();
    }
}
