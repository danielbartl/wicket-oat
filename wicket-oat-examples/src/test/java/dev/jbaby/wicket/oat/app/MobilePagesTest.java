package dev.jbaby.wicket.oat.app;

import org.apache.wicket.protocol.http.WebApplication;
import org.apache.wicket.util.tester.FormTester;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The mobile time-off demo, in US English, at 00:30 on Monday, 2 March in Vienna: Today, Capacity, Team and Add
 * absence, behind a bottom tab bar whose Team tab counts the tentative absences, two to start with.
 */
@SpringBootTest
@Import(MobilePagesTest.ShortlyAfterMidnight.class)
class MobilePagesTest {

    @Autowired
    private WebApplication wicketApp;

    @Autowired
    private Clock clock;

    private WicketTester tester;

    @BeforeEach
    void aTesterForTheExampleAppInUsEnglish() {
        tester = new WicketTester(wicketApp);
        tester.getSession().setLocale(Locale.US);
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(classes = {MobileTodayPage.class, MobileCapacityPage.class, MobileTeamPage.class, MobileAddAbsencePage.class})
    void givenATab_whenItIsOpened_thenTheBarHasFourTabsAndIsShownOnDesktopsToo(Class<? extends MobileBasePage> page) {
        // given: the tab's page

        // when
        tester.startPage(page);

        // then
        assertThat(tabs()).hasSize(4);
        assertThat(tester.getTagByWicketId("bottomNav").hasAttribute("data-always-visible")).isTrue();
    }

    @Test
    void givenTheCapacityTab_whenOpened_thenItIsTheCurrentTabAndAddAbsenceIsAFloatingButton() {
        // given: the page

        // when
        tester.startPage(MobileCapacityPage.class);

        // then
        List<TagTester> tabs = tabs();
        assertThat(tabs.get(1).getAttribute("aria-current")).isEqualTo("page");
        assertThat(tabs.get(3).getAttribute("aria-label")).isEqualTo("Add absence");
        assertThat(tabs.get(3).getAttributeContains("class", "oat-fab")).isTrue();
        assertThat(tester.getLastResponseAsString()).contains("<use href=\"#tab-capacity\"/>");
    }

    @Test
    void givenItIsStillSundayInUtc_whenTodayIsOpened_thenItIsTheDayOfTheAppsViennaClock() {
        // given: 23:30 UTC on Sunday

        // when
        tester.startPage(MobileTodayPage.class);

        // then
        assertThat(tester.getTagByWicketId("date").getValue()).isEqualTo("Monday, 2 March");
    }

    @Test
    void givenMiraOnVacation_whenSheIsAlsoAwayTodayAndTodayIsOpened_thenSheIsCountedOutOnceSoFourAreIn() {
        // given: everyone but Mira and Jonas is in
        tester.startPage(MobileTodayPage.class);
        LocalDate today = LocalDate.now(clock);
        DemoAbsences.add(new DemoAbsences.Absence("Mira Novak", DemoAbsences.Type.AWAY, today, today, false, false, false));

        // when
        tester.startPage(MobileTodayPage.class);

        // then
        assertThat(tester.getTagByWicketId("inCount").getValue()).isEqualTo("4");
    }

    @Test
    void givenMiraOnVacationAndAlsoAwayToday_whenCapacityIsOpened_thenTodaySaysFourOfSixIn() {
        // given
        tester.startPage(MobileTodayPage.class);
        LocalDate today = LocalDate.now(clock);
        DemoAbsences.add(new DemoAbsences.Absence("Mira Novak", DemoAbsences.Type.AWAY, today, today, false, false, false));

        // when
        tester.startPage(MobileCapacityPage.class);

        // then
        assertThat(tester.getTagByWicketId("count").getValue()).isEqualTo("4 of 6 in");
    }

    @Test
    void givenATentativeAbsenceFilledIn_whenAdded_thenTodaySaysSoAndTheTeamTabCountsThree() {
        // given
        tester.startPage(MobileAddAbsencePage.class);
        LocalDate start = LocalDate.now(clock).plusDays(20);
        FormTester form = tester.newFormTester("form");
        form.setValue("start", start.toString());
        form.setValue("end", start.plusDays(2).toString());
        form.select("type", 1);
        form.setValue("tentative", true);

        // when
        form.submit();

        // then
        assertThat(tester.getTagByWicketId("date").getValue()).isEqualTo("Monday, 2 March");
        assertThat(tester.getLastResponseAsString()).contains("Added your away as tentative.");
        assertThat(teamBadge()).isEqualTo("3");
    }

    @Test
    void givenALastDayBeforeTheFirst_whenAdded_thenItStaysOnTheFormAndAToastSaysItCantBe() {
        // given
        tester.startPage(MobileAddAbsencePage.class);
        LocalDate start = LocalDate.now(clock).plusDays(5);
        FormTester form = tester.newFormTester("form");
        form.setValue("start", start.toString());
        form.setValue("end", start.minusDays(1).toString());

        // when
        form.submit();

        // then
        assertThat(tester.getTagByWicketId("form")).isNotNull();
        assertThat(tester.getLastResponseAsString()).contains("ot.toast(\"The last day can't be before the first.\", null, {variant: \"danger\"})");
    }

    @Test
    void givenTwoTentativeAbsences_whenOneIsConfirmed_thenTheResponseShowsTheTeamTabCountingOne() {
        // given
        tester.startPage(MobileTeamPage.class);

        // when
        tester.clickLink("team:tentative:0:confirm");

        // then
        assertThat(tester.getLastResponseAsString()).contains("<span wicket:id=\"badge\" class=\"badge\">1</span>");
    }

    private List<TagTester> tabs() {
        return TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "wicket:id", "link", false);
    }

    private String teamBadge() {
        TagTester badge = tester.getTagByWicketId("badge");
        return badge == null ? null : badge.getValue();
    }

    /** 00:30 on Monday, 2 March in Vienna, while it is still Sunday in UTC. */
    @TestConfiguration(proxyBeanMethods = false)
    static class ShortlyAfterMidnight {

        @Bean
        @Primary
        Clock viennaShortlyAfterMidnight() {
            return Clock.fixed(Instant.parse("2026-03-01T23:30:00Z"), ZoneId.of("Europe/Vienna"));
        }
    }
}
