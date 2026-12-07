package dev.jbaby.wicket.oat.behaviors;

import org.apache.wicket.MarkupContainer;
import org.apache.wicket.markup.IMarkupResourceStreamProvider;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.util.resource.IResourceStream;
import org.apache.wicket.util.resource.StringResourceStream;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/** ClientSideClickBehavior: JavaScript run in the browser when a component is clicked, without a request. */
class ClientSideClickBehaviorTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenAScriptForClicks_whenThePageRenders_thenTheTagHasAnIdAndThePageRunsTheScriptOnItsClicks() {
        // given
        ClickPage page = new ClickPage();

        // when
        tester.startPage(page);

        // then
        String id = tester.getTagByWicketId("box").getAttribute("id");
        assertThat(id).isNotBlank();
        assertThat(tester.getLastResponseAsString())
                .contains("document.getElementById('" + id + "').addEventListener('click', function(e) { alert('clicked') });");
    }

    @Test
    void givenNoScript_whenTheBehaviorIsMade_thenItIsRejected() {
        // given
        String script = null;

        // when
        Throwable thrown = catchThrowable(() -> new ClientSideClickBehavior(script));

        // then
        assertThat(thrown).isInstanceOf(NullPointerException.class);
    }

    /** A box that alerts "clicked" when clicked. */
    public static class ClickPage extends WebPage implements IMarkupResourceStreamProvider {

        public ClickPage() {
            add(new WebMarkupContainer("box").add(new ClientSideClickBehavior("alert('clicked')")));
        }

        @Override
        public IResourceStream getMarkupResourceStream(MarkupContainer container, Class<?> containerClass) {
            return new StringResourceStream("<html><head></head><body><div wicket:id='box'></div></body></html>");
        }
    }
}
