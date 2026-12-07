package dev.jbaby.wicket.oat.components.form;

import dev.jbaby.wicket.oat.components.OatDialog;
import org.apache.wicket.MarkupContainer;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.ajax.markup.html.AjaxLink;
import org.apache.wicket.markup.IMarkupResourceStreamProvider;
import org.apache.wicket.markup.Markup;
import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.markup.html.panel.Fragment;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.LambdaModel;
import org.apache.wicket.model.LoadableDetachableModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.resource.IResourceStream;
import org.apache.wicket.util.resource.StringResourceStream;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * OatMultiSelectField: several values chosen from suggestions, each shown as a chip with a button to remove it.
 * The chips are kept until the form is submitted, and start again from the model each time the field is shown.
 */
class OatMultiSelectFieldTest {

    private static final String MEMBERS_SEARCH = "form:members:input:search";
    private static final String DIALOG_SEARCH = "dialog:dialog:form:content:tags:input:search";

    private final WicketTester tester = new WicketTester();

    @BeforeEach
    void inEnglish() {
        tester.getSession().setLocale(Locale.US);
    }

    // --- In a form ---

    @Test
    void givenAChosenMember_whenRendered_thenItIsAChipWithARemoveButtonBesideACollapsedSearchBoxNamedAfterTheField() {
        // given
        IModel<List<String>> model = Model.ofList(new ArrayList<>(List.of("Jordan Lee")));

        // when
        startMembers(model);

        // then
        assertThat(TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "class", "oat-chip", false)).hasSize(1);
        assertThat(tester.getLastResponseAsString()).contains("aria-label=\"Remove Jordan Lee\"").contains("aria-label=\"Members\"");
        assertThat(tester.getTagByWicketId("search").getAttribute("aria-expanded")).isEqualTo("false");
    }

    @Test
    void givenAChosenMember_whenAnotherIsChosen_thenBothAreChips() {
        // given
        startMembers(Model.ofList(new ArrayList<>(List.of("Jordan Lee"))));

        // when
        choose(MEMBERS_SEARCH, "Sam Rivera");

        // then
        assertThat(chips()).containsExactly("Jordan Lee", "Sam Rivera");
    }

    @Test
    void givenAChosenMember_whenChosenAgain_thenItIsAChipOnce() {
        // given
        startMembers(Model.ofList(new ArrayList<>(List.of("Jordan Lee"))));

        // when
        choose(MEMBERS_SEARCH, "Jordan Lee");

        // then
        assertThat(chipsOnThePage()).containsExactly("Jordan Lee");
    }

    @Test
    void givenAChosenMember_whenTextThatIsNoSuggestionIsChosen_thenNoChipIsAdded() {
        // given
        startMembers(Model.ofList(new ArrayList<>(List.of("Jordan Lee"))));

        // when
        choose(MEMBERS_SEARCH, "Nobody");

        // then
        assertThat(chipsOnThePage()).containsExactly("Jordan Lee");
    }

    @Test
    void givenTwoChips_whenSubmitted_thenTheModelIsBothValues() {
        // given
        IModel<List<String>> model = Model.ofList(new ArrayList<>(List.of("Jordan Lee")));
        startMembers(model);
        choose(MEMBERS_SEARCH, "Sam Rivera");

        // when
        tester.newFormTester("form").submit();

        // then
        assertThat(model.getObject()).containsExactly("Jordan Lee", "Sam Rivera");
    }

    @Test
    void givenARequiredFieldWhoseChipsWereAllRemoved_whenSubmitted_thenItIsRejectedAndTheModelKeepsItsValues() {
        // given
        IModel<List<String>> model = Model.ofList(new ArrayList<>(List.of("Jordan Lee", "Sam Rivera")));
        startMembers(model);
        tester.clickLink("form:members:input:chips:chip:0:remove");
        tester.clickLink("form:members:input:chips:chip:0:remove");

        // when
        tester.newFormTester("form").submit();

        // then
        assertThat(tester.getTagByWicketId("feedback").getValue()).isEqualTo("&#039;Members&#039; is required.");
        assertThat(model.getObject()).containsExactly("Jordan Lee", "Sam Rivera");
    }

    @Test
    void givenValuesWithoutEqualsLoadedAnewEachRequestAndAChipRemoved_whenSubmitted_thenThatValueIsGone() {
        // given: as entities from a database can be
        TagsModel model = new TagsModel();
        Form<Void> form = new Form<>("form");
        form.add(new OatMultiSelectField<Tag>("tags", "Tags", model).setDisplay(tag -> tag.name));
        tester.startComponentInPage(form, Markup.of("<form wicket:id='form'><div wicket:id='tags'></div></form>"));
        tester.clickLink("form:tags:input:chips:chip:0:remove");

        // when
        tester.newFormTester("form").submit();

        // then
        assertThat(model.saved).containsExactly("blue");
    }

    // --- In a dialog, for one record or another ---

    @Test
    void givenTheDialogOpenedForTheFirstRecord_whenOpenedForTheSecond_thenItShowsTheSecondsTags() {
        // given
        tester.startPage(TagsDialogPage.class);
        tester.clickLink("edit0");

        // when
        tester.clickLink("edit1");

        // then
        assertThat(chips()).containsExactly("blue");
        assertThat(tester.getLastResponseAsString()).contains(">blue<").doesNotContain(">red<");
    }

    @Test
    void givenTheDialogOpenedForTheFirstRecordAndThenTheSecond_whenConfirmed_thenEachRecordKeepsItsTags() {
        // given
        TagsDialogPage page = tester.startPage(TagsDialogPage.class);
        tester.clickLink("edit0");
        tester.clickLink("edit1");

        // when
        tester.executeAjaxEvent("dialog:dialog:form:confirm", "click");

        // then
        assertThat(page.records).containsExactly(List.of("red"), List.of("blue"));
    }

    @Test
    void givenATagAddedAndTheDialogCancelled_whenItIsOpenedAgain_thenTheTagIsGone() {
        // given
        TagsDialogPage page = tester.startPage(TagsDialogPage.class);
        tester.clickLink("edit1");
        choose(DIALOG_SEARCH, "green");
        tester.executeAjaxEvent("dialog:dialog", "close");

        // when
        tester.clickLink("edit1");

        // then
        assertThat(chips()).containsExactly("blue");
        assertThat(page.records.get(1)).containsExactly("blue");
    }

    @Test
    void givenATagAddedForTheSecondRecord_whenConfirmed_thenItIsSavedToTheSecondRecord() {
        // given
        TagsDialogPage page = tester.startPage(TagsDialogPage.class);
        tester.clickLink("edit0");
        tester.clickLink("edit1");
        choose(DIALOG_SEARCH, "green");

        // when
        tester.executeAjaxEvent("dialog:dialog:form:confirm", "click");

        // then
        assertThat(page.records).containsExactly(List.of("red"), List.of("blue", "green"));
    }

    @Test
    void givenTheSecondRecordsTagsSaved_whenTheDialogIsOpenedForTheFirst_thenItShowsTheFirstsTags() {
        // given
        tester.startPage(TagsDialogPage.class);
        tester.clickLink("edit1");
        choose(DIALOG_SEARCH, "green");
        tester.executeAjaxEvent("dialog:dialog:form:confirm", "click");

        // when
        tester.clickLink("edit0");

        // then
        assertThat(chips()).containsExactly("red");
    }

    private void startMembers(IModel<List<String>> model) {
        OatMultiSelectField<String> members = new OatMultiSelectField<String>("members", "Members", model)
                .setChoices(text -> List.of("Jordan Lee", "Sam Rivera", "Alex Kim").stream()
                        .filter(name -> name.toLowerCase(Locale.ROOT).contains(text.toLowerCase(Locale.ROOT)))
                        .toList());
        members.setRequired(true);
        Form<Void> form = new Form<>("form");
        form.add(members);
        tester.startComponentInPage(form, Markup.of("<form wicket:id='form'><div wicket:id='members'></div></form>"));
    }

    /** What the browser sends when the user picks a suggestion, or types text and leaves the search box. */
    private void choose(String searchPath, String text) {
        String inputName = tester.getTagByWicketId("search").getAttribute("name");
        tester.getRequest().getPostParameters().setParameterValue(inputName, text);
        tester.executeAjaxEvent(searchPath, "change");
    }

    /** The chips on the page rendered again, as an Ajax response renders them only when they change. */
    private List<String> chipsOnThePage() {
        tester.startPage(tester.getLastRenderedPage());
        return chips();
    }

    /** The chips shown, by their remove buttons' names. */
    private List<String> chips() {
        return Pattern.compile("aria-label=\"Remove ([^\"]*)\"").matcher(tester.getLastResponseAsString())
                .results().map(match -> match.group(1)).toList();
    }

    /** A value without equals(), as an entity can be. */
    static final class Tag implements Serializable {

        final String name;

        Tag(String name) {
            this.name = name;
        }
    }

    /** Loads new tags in each request, as from a database. */
    static final class TagsModel extends LoadableDetachableModel<List<Tag>> {

        final List<String> saved = new ArrayList<>(List.of("red", "blue"));

        @Override
        protected List<Tag> load() {
            return saved.stream().map(Tag::new).toList();
        }

        @Override
        public void setObject(List<Tag> tags) {
            saved.clear();
            tags.forEach(tag -> saved.add(tag.name));
            super.setObject(tags);
        }
    }

    /** One dialog editing the tags of whichever record's Edit link was clicked: red for the first, blue for the second. */
    public static class TagsDialogPage extends WebPage implements IMarkupResourceStreamProvider {

        public final List<List<String>> records = new ArrayList<>(List.of(new ArrayList<>(List.of("red")), new ArrayList<>(List.of("blue"))));
        private final OatDialog dialog = new OatDialog("dialog", "Tags");
        private int editing;

        public TagsDialogPage() {
            Fragment body = new Fragment(OatDialog.CONTENT_ID, "fields", this);
            body.add(new OatMultiSelectField<String>("tags", "Tags",
                    LambdaModel.of(() -> records.get(editing), tags -> records.set(editing, tags)))
                    .setChoices(text -> List.of("red", "blue", "green")));
            dialog.setContent(body);
            add(dialog);
            add(edit("edit0", 0), edit("edit1", 1));
        }

        private AjaxLink<Void> edit(String id, int record) {
            return new AjaxLink<>(id) {
                @Override
                public void onClick(AjaxRequestTarget target) {
                    editing = record;
                    dialog.open(target);
                }
            };
        }

        @Override
        public IResourceStream getMarkupResourceStream(MarkupContainer container, Class<?> containerClass) {
            return new StringResourceStream("<html><body><div wicket:id='dialog'></div><a wicket:id='edit0'></a><a wicket:id='edit1'></a>"
                    + "<wicket:fragment wicket:id='fields'><div wicket:id='tags'></div></wicket:fragment></body></html>");
        }
    }
}
