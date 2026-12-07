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
 * The table demo: three users with their email, role and status.
 */
@SpringBootTest
class TablePageTest {

    @Autowired
    private WebApplication wicketApp;

    private WicketTester tester;

    @BeforeEach
    void aTesterForTheExampleApp() {
        tester = new WicketTester(wicketApp);
    }

    @Test
    void givenTheTableDemo_whenOpened_thenItListsTheThreeUsersWithAliceActiveAsAdmin() {
        // given: the page

        // when
        tester.startPage(TablePage.class);

        // then
        assertThat(TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "wicket:id", "name", false)).extracting(TagTester::getValue)
                .containsExactly("Alice Johnson", "Bob Smith", "Carol White");
        assertThat(tester.getTagByWicketId("email").getValue()).isEqualTo("alice@example.com");
        assertThat(tester.getTagByWicketId("role").getValue()).isEqualTo("Admin");
        TagTester status = tester.getTagByWicketId("status");
        assertThat(status.getValue()).isEqualTo("Active");
        assertThat(status.getAttributeContains("class", "badge")).isTrue();
        assertThat(status.getAttribute("data-variant")).isEqualTo("success");
    }

}
