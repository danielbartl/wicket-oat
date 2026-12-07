package dev.jbaby.wicket.oat.behaviors;

import dev.jbaby.wicket.oat.Oat;
import dev.jbaby.wicket.oat.OatVariant;
import org.apache.wicket.MarkupContainer;
import org.apache.wicket.markup.IMarkupResourceStreamProvider;
import org.apache.wicket.markup.Markup;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.model.Model;
import org.apache.wicket.request.Url;
import org.apache.wicket.util.resource.IResourceStream;
import org.apache.wicket.util.resource.StringResourceStream;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The context menu: actions on a right click (or the context menu key) on any component. The entries travel as
 * data on the component's tag; wicket-oat.js shows them and tells the server which one was chosen.
 */
class ContextMenuBehaviorTest {

    private final WicketTester tester = new WicketTester();
    private final List<String> ran = new ArrayList<>();

    @Test
    void givenAnActionAndADangerousOne_whenRendered_thenTheTagCarriesThemAsJsonAndAUrlToRunThem() {
        // given
        ContextMenuBehavior menu = openAndDelete();

        // when
        startOnARow(menu);

        // then
        assertThat(tester.getTagByWicketId("row").getAttribute("data-oat-context-menu"))
                .isEqualTo("[{\"label\":\"Open \\\"draft\\\" <now>\"},{\"label\":\"Delete\",\"variant\":\"danger\"}]");
        assertThat(tester.getTagByWicketId("row").getAttribute("data-oat-context-url")).isNotEmpty();
    }

    @Test
    void givenALabelWithQuotesAndAngleBrackets_whenRendered_thenTheDataIsEscapedForTheAttribute() {
        // given
        ContextMenuBehavior menu = openAndDelete();

        // when
        startOnARow(menu);

        // then
        assertThat(tester.getLastResponseAsString()).contains("data-oat-context-menu=\"[{&quot;label&quot;:");
    }

    @Test
    void givenTwoActions_whenTheSecondIsChosen_thenItRuns() {
        // given
        ContextMenuBehavior menu = openAndDelete();
        startOnARow(menu);

        // when
        choose("1");

        // then
        assertThat(ran).containsExactly("delete");
    }

    @Test
    void givenTwoActions_whenAnEntryThatDoesNotExistIsChosen_thenNothingRuns() {
        // given
        ContextMenuBehavior menu = openAndDelete();
        startOnARow(menu);

        // when
        choose("7");

        // then
        assertThat(ran).isEmpty();
    }

    @Test
    void givenAContextMenuOnAPage_whenRendered_thenWicketOatsScriptComesAlong() {
        // given
        ContextMenuPage page = new ContextMenuPage();

        // when
        tester.startPage(page);

        // then
        assertThat(tester.getLastResponseAsString()).contains("wicket-oat.js");
    }

    private ContextMenuBehavior openAndDelete() {
        return Oat.Behaviors.contextMenu()
                .addAction("Open \"draft\" <now>", target -> ran.add("open"))
                .addAction(Model.of("Delete"), OatVariant.DANGER, target -> ran.add("delete"));
    }

    private void startOnARow(ContextMenuBehavior menu) {
        WebMarkupContainer row = new WebMarkupContainer("row");
        row.add(menu);
        tester.startComponentInPage(row, Markup.of("<div wicket:id='row' tabindex='0'></div>"));
    }

    /** What wicket-oat.js sends when the user chooses the entry at the index. */
    private void choose(String index) {
        tester.getRequest().getPostParameters().setParameterValue("action", index);
        tester.executeAjaxUrl(Url.parse(tester.getTagByWicketId("row").getAttribute("data-oat-context-url")));
    }

    /** A page with a context menu, to see its header contributions. */
    public static class ContextMenuPage extends WebPage implements IMarkupResourceStreamProvider {

        public ContextMenuPage() {
            add(new WebMarkupContainer("row").add(Oat.Behaviors.contextMenu().addAction("Open", target -> { })));
        }

        @Override
        public IResourceStream getMarkupResourceStream(MarkupContainer container, Class<?> containerClass) {
            return new StringResourceStream("<html><head></head><body><div wicket:id='row'></div></body></html>");
        }
    }
}
