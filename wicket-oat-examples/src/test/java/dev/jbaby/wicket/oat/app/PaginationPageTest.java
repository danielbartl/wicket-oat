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
 * The pagination demo: a custom pagination on page 3 of 5.
 */
@SpringBootTest
class PaginationPageTest {

    @Autowired
    private WebApplication wicketApp;

    private WicketTester tester;

    @BeforeEach
    void aTesterForTheExampleApp() {
        tester = new WicketTester(wicketApp);
    }

    @Test
    void givenTheCustomPagination_whenOpened_thenItIsANamedNavOfButtonsWithPageThreeCurrent() {
        // given: the page

        // when
        tester.startPage(PaginationPage.class);

        // then
        assertThat(tester.getTagByWicketId("pagination").getAttribute("aria-label")).isEqualTo("Pagination");
        TagTester menu = tester.getTagByWicketId("menu");
        assertThat(menu.getName()).isEqualTo("menu");
        assertThat(menu.getAttribute("class")).isEqualTo("buttons");
        assertThat(TagTester.createTagsByAttribute(menu.getMarkup(), "wicket:id", "link", false)).extracting(link -> link.getAttribute("aria-current"))
                .containsExactly(null, null, "page", null, null);
    }

}
