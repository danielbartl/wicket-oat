package dev.jbaby.wicket.oat.app;

import org.apache.wicket.protocol.http.WebApplication;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The app shell demo: a sidebar of groups whose App Shell link counts the open tasks, and a task list whose
 * Delete asks first.
 */
@SpringBootTest
class AppShellPageTest {

    @Autowired
    private WebApplication wicketApp;

    private WicketTester tester;

    @BeforeEach
    void aTesterForTheExampleApp() {
        tester = new WicketTester(wicketApp);
    }

    @Test
    void givenTheAppShell_whenOpened_thenTheSidebarHasThreeGroupsWithDemosOpenAsItHoldsThisPage() {
        // given: the page, one of the demos

        // when
        tester.startPage(AppShellPage.class);

        // then
        List<TagTester> groups = tags("menuGroup");
        assertThat(groups).extracting(group -> group.getChild("wicket:id", "label").getValue())
                .containsExactly("Demos", "Components", "Forms &amp; Data");
        assertThat(groups).extracting(group -> group.getAttribute("open")).containsExactly("open", null, null);
    }

    @Test
    void givenFourOpenTasks_whenTheAppShellIsOpened_thenItsSidebarLinkCountsFour() {
        // given: the demo's four tasks

        // when
        tester.startPage(AppShellPage.class);

        // then
        assertThat(tags("menuBadge")).extracting(TagTester::getValue).containsExactly("4");
    }

    @Test
    void givenTheTaskList_whenTheFirstTaskIsDeleted_thenADialogAsksFirst() {
        // given
        tester.startPage(AppShellPage.class);

        // when
        tester.executeAjaxEvent("tasks:task:0:delete", "click");

        // then
        assertThat(tester.getLastResponseAsString()).contains("Delete “Send the Q3 invoices”?");
    }

    @Test
    void givenTheDialogAskingToDeleteTheFirstTask_whenConfirmed_thenTheTaskIsGoneAndTheSidebarCountsThree() {
        // given
        tester.startPage(AppShellPage.class);
        tester.executeAjaxEvent("tasks:task:0:delete", "click");

        // when
        tester.executeAjaxEvent("confirm:dialog:form:confirm", "click");

        // then
        assertThat(tester.getLastResponseAsString())
                .contains("Renew the TLS certificate")
                .doesNotContain(">Send the Q3 invoices<");
        assertThat(tags("menuBadge")).extracting(TagTester::getValue).containsExactly("3");
    }

    private List<TagTester> tags(String wicketId) {
        return TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "wicket:id", wicketId, false);
    }
}
