package dev.jbaby.wicket.oat.app;

import org.apache.wicket.protocol.http.WebApplication;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

/** The dropdown demo: an Options menu, and the user menu of Grace Hopper, whose sign-out only says what it would do. */
@SpringBootTest
class DropdownPageTest {

    @Autowired
    private WebApplication wicketApp;

    private WicketTester tester;

    @BeforeEach
    void aTesterForTheExampleApp() {
        tester = new WicketTester(wicketApp);
    }

    @Test
    void givenTheOptionsDropdownFirstOnThePage_whenOpened_thenItsButtonOpensItsMenuStartingWithProfile() {
        // given: the page

        // when
        tester.startPage(DropdownPage.class);

        // then
        TagTester menu = tester.getTagByWicketId("menu");
        assertThat(tester.getTagByWicketId("trigger").getAttribute("popovertarget")).isEqualTo(menu.getAttribute("id"));
        assertThat(menu.getChild("wicket:id", "label").getValue()).isEqualTo("Profile");
    }

    @Test
    void givenTheUserMenu_whenOpened_thenItShowsGraceHopperWithTheInboxAsItsFirstLink() {
        // given: the page

        // when
        tester.startPage(DropdownPage.class);

        // then
        TagTester userMenu = tester.getTagByWicketId("userMenu");
        assertThat(userMenu.getChild("wicket:id", "name").getValue()).isEqualTo("Grace Hopper");
        assertThat(userMenu.getChild("wicket:id", "link").getAttribute("href")).isEqualTo("./inbox");
    }

    @Test
    void givenTheUserMenu_whenGraceSignsOut_thenThePageSaysSheWouldBeSignedOutNow() {
        // given
        tester.startPage(DropdownPage.class);

        // when
        tester.submitForm("userMenu:dropdown:menu:signOut");

        // then
        assertThat(tester.getLastResponseAsString()).contains("Grace would be signed out now.");
    }
}
