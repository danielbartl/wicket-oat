package dev.jbaby.wicket.oat.components;

import dev.jbaby.wicket.oat.components.OatPagingNavigatorTest.PagingPage;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** OatAjaxPagingNavigator: Oat's pagination, paging over Ajax by rendering the list and itself again. */
class OatAjaxPagingNavigatorTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenThreePagesOfItems_whenNextIsClicked_thenTheListAndTheNavigatorAreRenderedAgainWithTheSecondPage() {
        // given
        tester.startPage(PagingPage.class);

        // when
        tester.clickLink("ajaxNavigator:next");

        // then
        tester.assertComponentOnAjaxResponse("list");
        tester.assertComponentOnAjaxResponse("ajaxNavigator");
        assertThat(tester.getLastResponseAsString()).contains(">11<").doesNotContain(">10<");
    }
}
