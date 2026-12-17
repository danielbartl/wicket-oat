package dev.jbaby.wicket.oat;

import dev.jbaby.wicket.oat.app.HomePage;
import dev.jbaby.wicket.oat.app.MobileTodayPage;
import dev.jbaby.wicket.oat.app.showcase.ShowcasePage;
import org.apache.wicket.Page;
import org.apache.wicket.protocol.http.WebApplication;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The example app: a Spring Boot application whose Wicket application opens on the home page, with the Wicket Oat
 * logo as every page's icon.
 */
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

    /** A page on each of the app's layouts: the desktop one, the phone one and the showcase's own. */
    @ParameterizedTest(name = "{0}")
    @ValueSource(classes = {HomePage.class, MobileTodayPage.class, ShowcasePage.class})
    void givenAPage_whenItIsOpened_thenItsIconIsTheWicketOatLogo(Class<? extends Page> page) {
        // given
        WicketTester tester = new WicketTester(wicketApp);

        // when
        tester.startPage(page);

        // then: the head names one SVG icon, and its link serves the logo
        List<TagTester> icons = TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "rel", "icon", false);
        assertThat(icons).hasSize(1);
        assertThat(icons.getFirst().getAttribute("type")).isEqualTo("image/svg+xml");

        tester.executeUrl(icons.getFirst().getAttribute("href").replaceFirst("^(\\./|(\\.\\./)+)", ""));
        assertThat(tester.getLastResponse().getStatus()).isEqualTo(200);
        assertThat(tester.getLastResponseAsString()).contains("<title>Wicket Oat</title>");
        tester.destroy();
    }
}
