package dev.jbaby.wicket.oat.components;

import org.apache.wicket.MarkupContainer;
import org.apache.wicket.extensions.markup.html.repeater.data.table.PropertyColumn;
import org.apache.wicket.extensions.markup.html.repeater.util.SortableDataProvider;
import org.apache.wicket.markup.IMarkupResourceStreamProvider;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.markup.html.list.PageableListView;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.resource.IResourceStream;
import org.apache.wicket.util.resource.StringResourceStream;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import java.util.Iterator;
import java.util.List;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

/** OatPagingNavigator: Wicket's paging navigator as Oat's pagination, with the current page marked. */
class OatPagingNavigatorTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenThreePagesOfItems_whenTheFirstIsShown_thenTheNavigatorIsANavNamedPagination() {
        // given
        PagingPage page = new PagingPage();

        // when
        tester.startPage(page);

        // then
        assertThat(tester.getTagByWicketId("navigator").getChild("nav").getAttribute("aria-label")).isEqualTo("Pagination");
    }

    @Test
    void givenThreePagesOfItems_whenTheFirstIsShown_thenFirstIsADisabledOutlineButtonAndNextIsEnabled() {
        // given
        PagingPage page = new PagingPage();

        // when
        tester.startPage(page);

        // then
        TagTester first = tester.getTagByWicketId("first");
        assertThat(first.getAttribute("class")).isEqualTo("button outline small");
        assertThat(first.getAttribute("aria-disabled")).isEqualTo("true");
        assertThat(tester.getTagByWicketId("next").getAttribute("aria-disabled")).isNull();
    }

    @Test
    void givenThreePagesOfItems_whenTheFirstIsShown_thenItsLinkIsAFilledButtonMarkedAsTheCurrentPage() {
        // given
        PagingPage page = new PagingPage();

        // when
        tester.startPage(page);

        // then
        List<TagTester> pageLinks = TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "wicket:id", "pageLink", false)
                .subList(0, 3); // the plain navigator's
        assertThat(pageLinks).extracting(link -> link.getAttribute("class"))
                .containsExactly("button small", "button outline small", "button outline small");
        assertThat(pageLinks).extracting(link -> link.getAttribute("aria-current")).containsExactly("page", null, null);
    }

    @Test
    void givenThreePagesOfItems_whenTheThirdPagesLinkIsClicked_thenItsItemsShowAndOnlyLastIsDisabled() {
        // given
        tester.startPage(PagingPage.class);

        // when
        tester.clickLink("navigator:navigation:2:pageLink");

        // then
        assertThat(values()).containsExactly("21", "22", "23", "24", "25");
        assertThat(tester.getTagByWicketId("last").getAttribute("aria-disabled")).isEqualTo("true");
        assertThat(tester.getTagByWicketId("first").getAttribute("aria-disabled")).isNull();
    }

    @Test
    void givenADataTable_whenANavigatorOfYourOwnPagesIt_thenTheTableShowsThatPage() {
        // given
        tester.startPage(TablePage.class);

        // when
        tester.clickLink("pages:navigation:1:pageLink");

        // then
        assertThat(tester.getLastResponseAsString()).contains(">row10<").doesNotContain(">row9<");
    }

    private List<String> values() {
        return TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "wicket:id", "value", false).stream()
                .map(TagTester::getValue)
                .toList();
    }

    /** 25 items, 10 per page, with a plain and an Ajax navigator. */
    public static class PagingPage extends WebPage implements IMarkupResourceStreamProvider {

        public PagingPage() {
            WebMarkupContainer list = new WebMarkupContainer("list");
            list.setOutputMarkupId(true);
            add(list);
            PageableListView<Integer> items = new PageableListView<>("items", IntStream.rangeClosed(1, 25).boxed().toList(), 10) {
                @Override
                protected void populateItem(ListItem<Integer> item) {
                    item.add(new Label("value", item.getModel()));
                }
            };
            list.add(items);
            add(new OatPagingNavigator("navigator", items));
            add(new OatAjaxPagingNavigator("ajaxNavigator", items));
        }

        @Override
        public IResourceStream getMarkupResourceStream(MarkupContainer container, Class<?> containerClass) {
            return new StringResourceStream("<html><body>"
                    + "<ul wicket:id='list'><li wicket:id='items'><span wicket:id='value'></span></li></ul>"
                    + "<div wicket:id='navigator'></div><div wicket:id='ajaxNavigator'></div>"
                    + "</body></html>");
        }
    }

    /** A data table of 25 rows, 10 per page, with a navigator of its own below it. */
    public static class TablePage extends WebPage implements IMarkupResourceStreamProvider {

        public TablePage() {
            OatDataTable<String, String> table = new OatDataTable<>("table",
                    List.of(new PropertyColumn<>(Model.of("Value"), "toString")), new RowsProvider(25), 10);
            add(table);
            add(new OatPagingNavigator("pages", table));
        }

        @Override
        public IResourceStream getMarkupResourceStream(MarkupContainer container, Class<?> containerClass) {
            return new StringResourceStream("<html><body><div wicket:id='table'></div><div wicket:id='pages'></div></body></html>");
        }
    }

    /** Rows named row0, row1, … */
    static class RowsProvider extends SortableDataProvider<String, String> {

        private final int size;

        RowsProvider(int size) {
            this.size = size;
        }

        @Override
        public Iterator<? extends String> iterator(long first, long count) {
            return IntStream.range((int) first, (int) Math.min(first + count, size)).mapToObj(i -> "row" + i).iterator();
        }

        @Override
        public long size() {
            return size;
        }

        @Override
        public IModel<String> model(String row) {
            return Model.of(row);
        }
    }
}
