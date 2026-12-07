package dev.jbaby.wicket.oat.components;

import org.apache.wicket.MarkupContainer;
import org.apache.wicket.markup.IMarkupResourceStreamProvider;
import org.apache.wicket.markup.Markup;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.form.ChoiceRenderer;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.markup.html.form.FormComponent;
import org.apache.wicket.model.CompoundPropertyModel;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.model.ResourceModel;
import org.apache.wicket.util.resource.IResourceStream;
import org.apache.wicket.util.resource.StringResourceStream;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * OatFilter: choices as a group of chips, one of them chosen, such as the status of the orders shown.
 * Choosing a chip sets the model and runs an action over Ajax.
 */
class OatFilterTest {

    private static final String ORDER = "<div wicket:id='order'><div wicket:id='status'></div></div>";

    private final WicketTester tester = new WicketTester();

    @BeforeEach
    void inEnglish() {
        tester.getSession().setLocale(Locale.US);
    }

    @Test
    void givenThreeStatusesWithOpenChosen_whenRendered_thenTheyAreChipsWithOpenChecked() {
        // given
        FilterPage page = new FilterPage(false);

        // when
        tester.startPage(page);

        // then
        assertThat(texts()).containsExactly("Open", "Paid", "Overdue");
        assertThat(values()).containsExactly("open", "paid", "overdue");
        assertThat(checked()).containsExactly("checked", null, null);
    }

    @Test
    void givenAFilterWithoutAName_whenRendered_thenItIsAFieldsetNamedByTheId() {
        // given: no name, neither set nor in the .properties files
        FilterPage page = new FilterPage(false);

        // when
        tester.startPage(page);

        // then
        TagTester group = tester.getTagByWicketId("choice");
        assertThat(group.getName()).isEqualTo("fieldset");
        assertThat(group.getAttribute("aria-label")).isEqualTo("status");
    }

    @Test
    void givenAFilter_whenRendered_thenWicketOatsScriptIsThereToKeepEnterOnAChipFromSubmittingTheForm() {
        // given
        FilterPage page = new FilterPage(false);

        // when
        tester.startPage(page);

        // then
        assertThat(tester.getLastResponseAsString()).contains("wicket-oat");
    }

    @Test
    void givenOpenChosen_whenOverdueIsChosen_thenTheModelIsOverdueAndTheActionUpdatedThePage() {
        // given
        FilterPage page = tester.startPage(new FilterPage(false));

        // when
        choose("status", "overdue");

        // then
        assertThat(page.status.getObject()).isEqualTo("overdue");
        assertThat(page.changes).isEqualTo(1);
        assertThat(tester.getTagByWicketId("shown").getValue()).isEqualTo("overdue");
    }

    @Test
    void givenOpenChosen_whenOverdueIsChosen_thenTheChipsAreNotRenderedAgainSoTheChipKeepsTheFocus() {
        // given
        tester.startPage(new FilterPage(false));

        // when
        choose("status", "overdue");

        // then
        assertThat(tester.getLastResponseAsString()).doesNotContain("oat-filter-chip");
    }

    @Test
    void givenAnotherStatusAddedFirstAfterRendering_whenPaidIsChosen_thenTheModelIsPaid() {
        // given: the chip stands for its value, not its position
        FilterPage page = tester.startPage(new FilterPage(false));
        page.statuses.add(0, "cancelled");

        // when
        choose("status", "paid");

        // then
        assertThat(page.status.getObject()).isEqualTo("paid");
    }

    @Test
    void givenNoValueAllowedAndNoneChosen_whenRendered_thenAFirstChipAllWithoutAValueIsChecked() {
        // given
        FilterPage page = new FilterPage(false);
        page.filter.setNullValid(true);
        page.status.setObject(null);

        // when
        tester.startPage(page);

        // then
        assertThat(texts()).containsExactly("All", "Open", "Paid", "Overdue");
        assertThat(values().get(0)).isEmpty();
        assertThat(checked().get(0)).isEqualTo("checked");
    }

    @Test
    void givenNoValueAllowedAndOpenChosen_whenAllIsChosen_thenTheModelIsEmptyAndTheActionRan() {
        // given
        FilterPage page = new FilterPage(false);
        page.filter.setNullValid(true);
        tester.startPage(page);

        // when
        choose("status", "");

        // then
        assertThat(page.status.getObject()).isNull();
        assertThat(page.changes).isEqualTo(1);
    }

    @ParameterizedTest(name = "\"{0}\"")
    @ValueSource(strings = {"", "no-such-status"})
    void givenNoValueAllowed_whenNoValueOrOneNotAmongTheChoicesIsSent_thenTheModelKeepsItsValueAndTheActionDoesNotRun(String sent) {
        // given: as a request made up, or one from before "All" was turned off, would send
        FilterPage page = tester.startPage(new FilterPage(false));

        // when
        choose("status", sent);

        // then
        assertThat(page.status.getObject()).isEqualTo("open");
        assertThat(page.changes).isZero();
    }

    @Test
    void givenAFilterInsideAPagesForm_whenPaidIsChosen_thenTheModelIsPaidAndTheActionRan() {
        // given
        FilterPage page = tester.startPage(new FilterPage(true));

        // when
        choose("outer:status", "paid");

        // then
        assertThat(page.status.getObject()).isEqualTo("paid");
        assertThat(page.changes).isEqualTo(1);
    }

    @Test
    void givenChoicesThatCountTheirLoads_whenRendered_thenTheyAreLoadedOnce() {
        // given
        AtomicInteger loads = new AtomicInteger();
        OatFilter<String> filter = new OatFilter<>("status", Model.of("open"), (IModel<List<String>>) () -> {
            loads.incrementAndGet();
            return List.of("open", "paid");
        });

        // when
        tester.startComponentInPage(filter);

        // then
        assertThat(loads).hasValue(1);
    }

    @Test
    void givenAChoiceAddedAfterRendering_whenRenderedAgain_thenItIsAChipToo() {
        // given
        List<String> statuses = new ArrayList<>(List.of("open", "paid"));
        OatFilter<String> filter = new OatFilter<>("status", Model.of("open"), (IModel<List<String>>) () -> statuses);
        tester.startComponentInPage(filter);
        statuses.add("overdue");

        // when
        tester.startComponentInPage(filter);

        // then
        assertThat(chips()).hasSize(3);
    }

    @Test
    void givenNullAmongTheChoices_whenRendered_thenItIsLeftOut() {
        // given
        OatFilter<String> filter = new OatFilter<>("status", Model.of("open"), Model.ofList(Arrays.asList(null, "open", "paid")));

        // when
        tester.startComponentInPage(filter);

        // then
        assertThat(texts()).containsExactly("open", "paid");
    }

    @Test
    void givenValuesWithoutEqualsLoadedAgain_whenRendered_thenTheChosenOneIsCheckedByItsId() {
        // given
        OatFilter<Category> filter = new OatFilter<>("category", Model.of(new Category("books")),
                (IModel<List<Category>>) () -> List.of(new Category("music"), new Category("books")));
        filter.setChoiceRenderer(new ChoiceRenderer<>("code", "code"));

        // when
        tester.startComponentInPage(filter);

        // then
        assertThat(checked()).containsExactly(null, "checked");
    }

    @Test
    void givenNoModelInsideACompoundPropertyModel_whenRendered_thenThePropertyNamedByTheIdIsChecked() {
        // given
        WebMarkupContainer order = orderWithStatusFilter(new Order());

        // when
        tester.startComponentInPage(order, Markup.of(ORDER));

        // then
        assertThat(checked()).containsExactly("checked", null);
    }

    @Test
    void givenNoModelInsideACompoundPropertyModel_whenPaidIsChosen_thenThePropertyNamedByTheIdIsPaid() {
        // given
        Order order = new Order();
        tester.startComponentInPage(orderWithStatusFilter(order), Markup.of(ORDER));

        // when
        choose("order:status", "paid");

        // then
        assertThat(order.getStatus()).isEqualTo("paid");
    }

    @Test
    void givenAName_whenRendered_thenTheGroupHasIt() {
        // given
        FilterPage page = new FilterPage(false);
        page.filter.setLabel(Model.of("Status"));

        // when
        tester.startPage(page);

        // then
        assertThat(tester.getTagByWicketId("choice").getAttribute("aria-label")).isEqualTo("Status");
    }

    @Test
    void givenAGermanUserAndNoValueAllowed_whenRendered_thenAllIsInGerman() {
        // given
        tester.getSession().setLocale(Locale.GERMAN);
        FilterPage page = new FilterPage(false);
        page.filter.setNullValid(true);

        // when
        tester.startPage(page);

        // then
        assertThat(texts().get(0)).isEqualTo("Alle");
    }

    @Test
    void givenANameFromTheResources_whenRendered_thenTheGroupHasItLookedUpForTheFilter() {
        // given: orders.status in OatFilterTest$FilterPage.properties
        FilterPage page = new FilterPage(false);
        page.filter.setLabel(new ResourceModel("orders.status"));

        // when
        tester.startPage(page);

        // then
        assertThat(tester.getTagByWicketId("choice").getAttribute("aria-label")).isEqualTo("Order status");
    }

    /** Clicks a chip of the filter at the path, as the browser sends it: the input set to the chip's value. */
    private void choose(String filterPath, String value) {
        String path = filterPath + ":form:choice";
        FormComponent<?> choice = (FormComponent<?>) tester.getComponentFromLastRenderedPage(path);
        tester.getRequest().getPostParameters().setParameterValue(choice.getInputName(), value);
        tester.executeAjaxEvent(path, "change");
    }

    private static WebMarkupContainer orderWithStatusFilter(Order order) {
        WebMarkupContainer container = new WebMarkupContainer("order", new CompoundPropertyModel<>(order));
        container.add(new OatFilter<String>("status", null, Model.ofList(List.of("open", "paid"))));
        return container;
    }

    private List<TagTester> chips() {
        return TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "class", "oat-filter-chip", false);
    }

    private List<String> texts() {
        return chips().stream().map(chip -> chip.getValue().replaceAll("<[^>]+>", "").trim()).toList();
    }

    private List<String> values() {
        return chips().stream().map(chip -> chip.getChild("type", "radio").getAttribute("value")).toList();
    }

    private List<String> checked() {
        return chips().stream().map(chip -> chip.getChild("type", "radio").getAttribute("checked")).toList();
    }

    /** A status filter above the status it shows, optionally inside a form of the page. */
    public static class FilterPage extends WebPage implements IMarkupResourceStreamProvider {

        public final Model<String> status = Model.of("open");
        public final List<String> statuses = new ArrayList<>(List.of("open", "paid", "overdue"));
        public final OatFilter<String> filter;
        public int changes;
        private final boolean nested;

        public FilterPage(boolean nested) {
            this.nested = nested;
            Label shown = new Label("shown", status);
            shown.setOutputMarkupId(true);
            add(shown);

            filter = OatFilter.onChange("status", status, Model.ofList(statuses), target -> {
                changes++;
                target.add(shown);
            });
            filter.setChoiceRenderer(new ChoiceRenderer<String>() {
                @Override
                public Object getDisplayValue(String status) {
                    return status.substring(0, 1).toUpperCase(Locale.ROOT) + status.substring(1);
                }

                @Override
                public String getIdValue(String status, int index) {
                    return status;
                }
            });
            if (nested) {
                Form<Void> outer = new Form<>("outer");
                add(outer);
                outer.add(filter);
            } else {
                add(filter);
            }
        }

        @Override
        public IResourceStream getMarkupResourceStream(MarkupContainer container, Class<?> containerClass) {
            String filterTag = "<div wicket:id='status'></div>";
            return new StringResourceStream("<html><body>"
                    + (nested ? "<form wicket:id='outer'>" + filterTag + "</form>" : filterTag)
                    + "<span wicket:id='shown'></span></body></html>");
        }
    }

    /** A value without equals(), loaded again for each request, as an entity often is. */
    public static class Category implements Serializable {

        private final String code;

        public Category(String code) {
            this.code = code;
        }

        public String getCode() {
            return code;
        }
    }

    /** An order whose status a filter edits through a CompoundPropertyModel. */
    public static class Order implements Serializable {

        private String status = "open";

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }
}
