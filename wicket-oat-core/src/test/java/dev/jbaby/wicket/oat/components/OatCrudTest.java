package dev.jbaby.wicket.oat.components;

import dev.jbaby.wicket.oat.components.form.OatTextField;
import org.apache.wicket.MarkupContainer;
import org.apache.wicket.extensions.markup.html.repeater.data.table.IColumn;
import org.apache.wicket.extensions.markup.html.repeater.data.table.LambdaColumn;
import org.apache.wicket.extensions.markup.html.repeater.util.SortableDataProvider;
import org.apache.wicket.markup.IMarkupResourceStreamProvider;
import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.markup.html.panel.Panel;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.resource.IResourceStream;
import org.apache.wicket.util.resource.StringResourceStream;
import org.apache.wicket.util.tester.FormTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * OatCrud: a table of records with New, and Edit and Delete on each row. New and Edit open an editor dialog;
 * Delete asks first.
 */
class OatCrudTest {

    private static final String EDITOR_FORM = "crud:editor:dialog:form";
    private static final String FIRST_ROW_EDIT = "crud:table:table:body:rows:1:cells:3:cell:menu:items:0";
    private static final String SECOND_ROW_DELETE = "crud:table:table:body:rows:2:cells:3:cell:menu:items:1";

    private final WicketTester tester = new WicketTester();

    @BeforeEach
    void inEnglish() {
        tester.getSession().setLocale(Locale.US);
    }

    @Test
    void givenTwoCustomers_whenRendered_thenThereIsANewButtonAndEachRowHasEditAndDelete() {
        // given
        CustomersPage page = new CustomersPage();

        // when
        tester.startPage(page);

        // then
        assertThat(tester.getLastResponseAsString()).contains(">New<").contains("Edit").contains("Delete");
    }

    @Test
    void givenTheTable_whenNewIsClicked_thenTheEditorOpensForANewEntry() {
        // given
        tester.startPage(CustomersPage.class);

        // when
        tester.clickLink("crud:table:toolbar:new");

        // then
        assertThat(tester.getLastResponseAsString()).contains(">New entry<").contains(">Save<");
    }

    @Test
    void givenANewEntryWithoutTheRequiredName_whenSaved_thenNothingIsSaved() {
        // given
        CustomersPage page = tester.startPage(CustomersPage.class);
        tester.clickLink("crud:table:toolbar:new");
        tester.newFormTester(EDITOR_FORM).setValue("content:name:input", "");

        // when
        tester.executeAjaxEvent(EDITOR_FORM + ":confirm", "click");

        // then
        assertThat(page.log).isEmpty();
        assertThat(page.customers).hasSize(2);
    }

    @Test
    void givenANewEntryFilledIn_whenSaved_thenItIsSavedAndShowsInTheTable() {
        // given
        CustomersPage page = tester.startPage(CustomersPage.class);
        tester.clickLink("crud:table:toolbar:new");
        FormTester editor = tester.newFormTester(EDITOR_FORM);
        editor.setValue("content:name:input", "Initech");
        editor.setValue("content:city:input", "Munich");

        // when
        tester.executeAjaxEvent(EDITOR_FORM + ":confirm", "click");

        // then
        assertThat(page.log).containsExactly("saved Initech/Munich");
        assertThat(page.customers).hasSize(3);
        assertThat(tester.getLastResponseAsString()).contains("Initech");
    }

    @Test
    void givenARow_whenEditIsClicked_thenTheEditorOpensTitledWithTheRecordAndShowingItsValues() {
        // given
        tester.startPage(CustomersPage.class);

        // when
        tester.executeAjaxEvent(FIRST_ROW_EDIT, "click");

        // then
        assertThat(tester.getLastResponseAsString()).contains(">Edit ACME<").contains("value=\"Vienna\"");
    }

    @Test
    void givenARecordInTheEditorWithoutTheRequiredName_whenSaved_thenTheRecordIsLeftAsItWas() {
        // given
        CustomersPage page = tester.startPage(CustomersPage.class);
        tester.executeAjaxEvent(FIRST_ROW_EDIT, "click");
        FormTester editor = tester.newFormTester(EDITOR_FORM);
        editor.setValue("content:name:input", "");
        editor.setValue("content:city:input", "Graz");

        // when
        tester.executeAjaxEvent(EDITOR_FORM + ":confirm", "click");

        // then
        assertThat(page.customers.get(0).city).isEqualTo("Vienna");
        assertThat(page.log).isEmpty();
    }

    @Test
    void givenARecordChangedInTheEditor_whenSaved_thenItIsSaved() {
        // given
        CustomersPage page = tester.startPage(CustomersPage.class);
        tester.executeAjaxEvent(FIRST_ROW_EDIT, "click");
        FormTester editor = tester.newFormTester(EDITOR_FORM);
        editor.setValue("content:name:input", "ACME GmbH");
        editor.setValue("content:city:input", "Graz");

        // when
        tester.executeAjaxEvent(EDITOR_FORM + ":confirm", "click");

        // then
        assertThat(page.log).containsExactly("saved ACME GmbH/Graz");
    }

    @Test
    void givenARecordInTheEditor_whenTheUserCancels_thenTheEditorClosesWithoutItsFieldsAndNothingIsSaved() {
        // given
        CustomersPage page = tester.startPage(CustomersPage.class);
        tester.executeAjaxEvent(FIRST_ROW_EDIT, "click");

        // when: Cancel, Escape or a click on the backdrop
        tester.executeAjaxEvent("crud:editor:dialog", "close");

        // then
        assertThat(page.crud.getEditor().isOpen()).isFalse();
        assertThat(tester.getTagByWicketId("form")).as("the editor's form, rendered again").isNotNull();
        assertThat(tester.getLastResponseAsString()).doesNotContain("value=\"Vienna\"");
        assertThat(page.log).isEmpty();
    }

    @Test
    void givenARow_whenDeleteIsClicked_thenTheUserIsAskedFirst() {
        // given
        CustomersPage page = tester.startPage(CustomersPage.class);

        // when
        tester.executeAjaxEvent(SECOND_ROW_DELETE, "click");

        // then
        assertThat(tester.getLastResponseAsString()).contains("Delete Globex?").contains("This can&#039;t be undone.");
        assertThat(page.customers).hasSize(2);
    }

    @Test
    void givenTheQuestionWhetherToDelete_whenConfirmed_thenTheRecordIsDeleted() {
        // given
        CustomersPage page = tester.startPage(CustomersPage.class);
        tester.executeAjaxEvent(SECOND_ROW_DELETE, "click");

        // when
        tester.executeAjaxEvent("crud:confirm:dialog:form:confirm", "click");

        // then
        assertThat(page.log).containsExactly("deleted Globex");
        assertThat(page.customers).hasSize(1);
    }

    public static final class Customer implements Serializable {

        String name;
        String city;

        Customer(String name, String city) {
            this.name = name;
            this.city = city;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getCity() {
            return city;
        }

        public void setCity(String city) {
            this.city = city;
        }
    }

    /** The editor: two Oat fields found by property name through the CompoundPropertyModel. */
    public static final class CustomerFields extends Panel implements IMarkupResourceStreamProvider {

        public CustomerFields(String id, IModel<Customer> model) {
            super(id, model);
            add(new OatTextField<String>("name", Model.of("Name"), null).setRequired(true));
            add(new OatTextField<String>("city", Model.of("City"), null));
        }

        @Override
        public IResourceStream getMarkupResourceStream(MarkupContainer container, Class<?> containerClass) {
            return new StringResourceStream("<wicket:panel><div wicket:id='name'></div><div wicket:id='city'></div></wicket:panel>");
        }
    }

    /** ACME in Vienna and Globex in Berlin; what is saved or deleted is logged. */
    public static class CustomersPage extends WebPage implements IMarkupResourceStreamProvider {

        public final List<Customer> customers = new ArrayList<>(List.of(new Customer("ACME", "Vienna"), new Customer("Globex", "Berlin")));
        public final List<String> log = new ArrayList<>();
        public final OatCrud<Customer, String> crud;

        public CustomersPage() {
            List<IColumn<Customer, String>> columns = List.of(
                    new LambdaColumn<>(Model.of("Name"), Customer::getName),
                    new LambdaColumn<>(Model.of("City"), Customer::getCity));
            crud = new OatCrud<>("crud", columns, new SortableDataProvider<Customer, String>() {
                @Override
                public Iterator<? extends Customer> iterator(long first, long count) {
                    return customers.stream().skip(first).limit(count).iterator();
                }

                @Override
                public long size() {
                    return customers.size();
                }

                @Override
                public IModel<Customer> model(Customer customer) {
                    return Model.of(customer);
                }
            }, 10)
                    .setEditor(CustomerFields::new)
                    .setNewItem(() -> new Customer(null, null))
                    .setTitle(Customer::getName)
                    .setOnSave((target, customer) -> {
                        if (!customers.contains(customer)) {
                            customers.add(customer);
                        }
                        log.add("saved " + customer.name + "/" + customer.city);
                    })
                    .setOnDelete((target, customer) -> {
                        customers.remove(customer);
                        log.add("deleted " + customer.name);
                    });
            add(crud);
        }

        @Override
        public IResourceStream getMarkupResourceStream(MarkupContainer container, Class<?> containerClass) {
            return new StringResourceStream("<html><head></head><body><div wicket:id='crud'></div></body></html>");
        }
    }
}
