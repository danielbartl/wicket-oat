package dev.jbaby.wicket.oat.components;

import org.apache.wicket.MarkupContainer;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.ajax.markup.html.AjaxLink;
import org.apache.wicket.markup.IMarkupResourceStreamProvider;
import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.markup.html.list.ListView;
import org.apache.wicket.markup.html.panel.Fragment;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.resource.IResourceStream;
import org.apache.wicket.util.resource.StringResourceStream;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * OatMasterDetail: a list beside the details of the item selected in it. On a phone, one of them shows at a time,
 * and a Back button goes from the details to the list.
 */
class OatMasterDetailTest {

    private final WicketTester tester = new WicketTester();

    @BeforeEach
    void inEnglish() {
        tester.getSession().setLocale(Locale.US);
    }

    @Test
    void givenNothingSelected_whenRendered_thenTheListShowsOnPhonesAndTheDetailAreaAsksForASelection() {
        // given
        CustomersPage page = new CustomersPage();

        // when
        tester.startPage(page);

        // then
        TagTester root = tester.getTagByWicketId("customers");
        assertThat(root.getAttribute("class")).isEqualTo("oat-master-detail");
        assertThat(root.getAttribute("data-showing")).isEqualTo("master");
        assertThat(tester.getLastResponseAsString()).contains("Select an item to see its details.");
    }

    @Test
    void givenTheList_whenAnItemIsClicked_thenItIsSelectedAndItsDetailsShowAlsoOnPhones() {
        // given
        CustomersPage page = tester.startPage(CustomersPage.class);

        // when
        tester.clickLink("customers:master:items:1:link");

        // then
        assertThat(page.customers.getSelection().getObject()).isEqualTo("Globex");
        assertThat(page.customers.isSelected("Globex")).isTrue();
        assertThat(tester.getLastResponseAsString()).contains("Details of Globex").contains("dataset.showing='detail'");
    }

    @Test
    void givenAnItemsDetails_whenBackIsClicked_thenPhonesShowTheListAgainAndTheItemStaysSelected() {
        // given
        CustomersPage page = tester.startPage(CustomersPage.class);
        tester.clickLink("customers:master:items:1:link");

        // when
        tester.clickLink("customers:detailArea:back");

        // then
        assertThat(tester.getLastResponseAsString()).contains("dataset.showing='master'");
        assertThat(page.customers.getSelection().getObject()).isEqualTo("Globex");
    }

    @Test
    void givenAListWithAnotherIdThanItIsGiven_whenSet_thenItIsRejected() {
        // given
        OatMasterDetail<String> masterDetail = new OatMasterDetail<>("md", new Model<>());

        // when
        Throwable thrown = catchThrowable(() -> masterDetail.setMaster(id -> new Label("other")));

        // then
        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void givenDetailsWithAnotherIdThanTheyAreGiven_whenSetWithAnItemSelected_thenTheyAreRejected() {
        // given
        OatMasterDetail<String> masterDetail = new OatMasterDetail<>("md", Model.of("x"));

        // when
        Throwable thrown = catchThrowable(() -> masterDetail.setDetail((id, item) -> new Label("other")));

        // then
        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }

    /** Two customers in a list, each shown as "Details of" its name. */
    public static class CustomersPage extends WebPage implements IMarkupResourceStreamProvider {

        public final OatMasterDetail<String> customers = new OatMasterDetail<>("customers", new Model<>());

        public CustomersPage() {
            add(customers);
            customers.setMaster(id -> {
                Fragment list = new Fragment(id, "list", this);
                list.add(new ListView<>("items", List.of("ACME", "Globex")) {
                    @Override
                    protected void populateItem(ListItem<String> item) {
                        item.add(new AjaxLink<Void>("link") {
                            @Override
                            public void onClick(AjaxRequestTarget target) {
                                customers.select(target, item.getModelObject());
                            }
                        }.setBody(item.getModel()));
                    }
                });
                return list;
            });
            customers.setDetail((id, customer) -> new Label(id, () -> "Details of " + customer.getObject()));
        }

        @Override
        public IResourceStream getMarkupResourceStream(MarkupContainer container, Class<?> containerClass) {
            return new StringResourceStream("<html><body><div wicket:id='customers'></div>"
                    + "<wicket:fragment wicket:id='list'><ul><li wicket:id='items'><a wicket:id='link'></a></li></ul></wicket:fragment>"
                    + "</body></html>");
        }
    }
}
