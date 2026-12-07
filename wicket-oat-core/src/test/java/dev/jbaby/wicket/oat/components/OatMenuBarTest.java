package dev.jbaby.wicket.oat.components;

import dev.jbaby.wicket.oat.OatVariant;
import org.apache.wicket.MarkupContainer;
import org.apache.wicket.markup.IMarkupResourceStreamProvider;
import org.apache.wicket.markup.Markup;
import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.model.Model;
import org.apache.wicket.request.mapper.parameter.PageParameters;
import org.apache.wicket.util.resource.IResourceStream;
import org.apache.wicket.util.resource.StringResourceStream;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** OatMenuBar: a row of small ghost buttons, links and menus, such as the commands for a record. */
class OatMenuBarTest {

    private final WicketTester tester = new WicketTester();
    private final List<String> ran = new ArrayList<>();

    @Test
    void givenAnActionALinkAndAMenu_whenRendered_thenTheyAreSmallGhostButtonsAndTheMenusEntriesMenuItems() {
        // given
        OatMenuBar commands = commands();

        // when
        start(commands);

        // then
        assertThat(tester.getTagByWicketId("button").getAttribute("class")).isEqualTo("ghost small");
        assertThat(tester.getTagByWicketId("link").getAttribute("class")).isEqualTo("button ghost small");
        List<TagTester> entries = TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "role", "menuitem", false);
        assertThat(entries).hasSize(2);
        assertThat(entries.get(1).getAttribute("data-variant")).isEqualTo("danger");
    }

    @Test
    void givenAMenuBar_whenItsActionIsClicked_thenItRuns() {
        // given
        start(commands());

        // when
        tester.clickLink("commands:items:1:button");

        // then
        assertThat(ran).containsExactly("save");
    }

    @Test
    void givenAMenuBar_whenAMenusEntryIsClicked_thenItRunsAndTheMenuCloses() {
        // given
        start(commands());

        // when
        tester.executeAjaxEvent("commands:items:3:dropdown:menu:items:0", "click");

        // then
        assertThat(ran).containsExactly("csv");
        assertThat(tester.getLastResponseAsString()).contains("hidePopover()");
    }

    @Test
    void givenLinksToThisPageWithOtherParameters_whenRendered_thenOnlyTheLinkWithTheCurrentParametersIsTheCurrentPage() {
        // given
        PageParameters paid = new PageParameters().add("status", "paid");

        // when
        tester.startPage(InvoicesPage.class, paid);

        // then
        assertThat(TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "wicket:id", "link", false))
                .extracting(link -> link.getAttribute("aria-current")).containsExactly(null, "page");
    }

    /** Save, a link Home, and an Export menu with CSV and a dangerous Delete all. */
    private OatMenuBar commands() {
        OatMenuBar bar = new OatMenuBar("commands")
                .addAction("Save", target -> ran.add("save"))
                .addLink("Home", ParamLayoutPage.SecretPage.class);
        bar.addMenu("Export")
                .addAction("CSV", target -> ran.add("csv"))
                .addAction(Model.of("Delete all"), OatVariant.DANGER, target -> ran.add("delete"));
        return bar;
    }

    private void start(OatMenuBar bar) {
        tester.startComponentInPage(bar, Markup.of("<nav wicket:id='commands' aria-label='Invoice'></nav>"));
    }

    /** Links to itself, filtered two ways, as a page of invoices might. */
    public static class InvoicesPage extends WebPage implements IMarkupResourceStreamProvider {

        public InvoicesPage(PageParameters parameters) {
            super(parameters);
            add(new OatMenuBar("bar")
                    .addLink(Model.of("Open"), InvoicesPage.class, new PageParameters().add("status", "open"))
                    .addLink(Model.of("Paid"), InvoicesPage.class, new PageParameters().add("status", "paid")));
        }

        @Override
        public IResourceStream getMarkupResourceStream(MarkupContainer container, Class<?> containerClass) {
            return new StringResourceStream("<html><body><nav wicket:id='bar' aria-label='Invoices'></nav></body></html>");
        }
    }
}
