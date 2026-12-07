package dev.jbaby.wicket.oat.components;

import org.apache.wicket.core.util.lang.WicketObjects;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * OatList: rows with a title, a line under it, and parts in front and at the end, such as an avatar and a badge.
 * With an action, each row is a link; without rows, an empty state shows instead.
 */
class OatListTest {

    private static final List<Person> TEAM = List.of(new Person("Ada Lovelace", "Engineer"), new Person("Alan Turing", null));
    private static final String FIRST_ROW_LINK = "team:list:rows:0:link";
    private static final String SECOND_ROW_LINK = "team:list:rows:1:link";

    private final WicketTester tester = new WicketTester();
    private final ArrayList<String> clicked = new ArrayList<>();

    @Test
    void givenTwoPeople_whenRendered_thenTheyAreRowsOfAnUnstyledListWithTheirNamesAsTitles() {
        // given
        OatList<Person> team = new OatList<>("team", Model.ofList(TEAM), Person::name);

        // when
        tester.startComponentInPage(team);

        // then
        TagTester list = tester.getTagByWicketId("list");
        assertThat(list.getName()).isEqualTo("ul");
        assertThat(list.getAttribute("class")).isEqualTo("unstyled oat-list");
        assertThat(tags("rows")).hasSize(2).allMatch(row -> "oat-list-row".equals(row.getAttribute("class")));
        assertThat(tags("title")).extracting(TagTester::getValue).containsExactly("Ada Lovelace", "Alan Turing");
        assertThat(tags("empty")).isEmpty();
    }

    @Test
    void givenASubtitleMissingForOnePerson_whenRendered_thenOnlyTheOtherHasTheLineUnderTheTitle() {
        // given
        OatList<Person> team = new OatList<>("team", Model.ofList(TEAM), Person::name).setSubtitle(Person::role);

        // when
        tester.startComponentInPage(team);

        // then
        assertThat(tags("subtitle")).extracting(TagTester::getValue).containsExactly("Engineer");
    }

    @Test
    void givenAnAvatarInFrontAndABadgeAtTheEnd_whenRendered_thenEachRowHasThem() {
        // given
        OatList<Person> team = new OatList<>("team", Model.ofList(TEAM), Person::name)
                .setLeading((id, person) -> new OatAvatar(id, person.getObject().name().substring(0, 1)))
                .setTrailing((id, person) -> new OatBadge(id, "Team"));

        // when
        tester.startComponentInPage(team);

        // then
        assertThat(tester.getLastResponseAsString()).contains("data-variant=\"avatar\"").contains(">Team<");
    }

    @Test
    void givenNoPartsInFrontNorAtTheEnd_whenRendered_thenTheirPlacesAreEmptySoTheCssHidesThem() {
        // given
        OatList<Person> team = new OatList<>("team", Model.ofList(TEAM), Person::name);

        // when
        tester.startComponentInPage(team);

        // then
        assertThat(tester.getLastResponseAsString())
                .contains("<div class=\"oat-list-leading\"></div>")
                .contains("<div class=\"oat-list-trailing\"></div>");
    }

    @Test
    void givenNoAction_whenRendered_thenNoTitleIsALink() {
        // given: not even a disabled AjaxLink, which would want a markup id it can't render
        OatList<Person> team = new OatList<>("team", Model.ofList(TEAM), Person::name);

        // when
        tester.startComponentInPage(team);

        // then
        assertThat(tags("link")).isEmpty();
    }

    @Test
    void givenAnAction_whenRendered_thenEachRowIsALinkCoveringIt() {
        // given
        OatList<Person> team = new OatList<>("team", Model.ofList(TEAM), Person::name).setOnClick((target, person) -> clicked.add(person.name()));

        // when
        tester.startComponentInPage(team);

        // then
        assertThat(tags("link")).hasSize(2).allMatch(link -> "unstyled oat-list-link".equals(link.getAttribute("class")));
    }

    @Test
    void givenAnAction_whenTheSecondRowIsClicked_thenTheActionGetsThatPerson() {
        // given
        tester.startComponentInPage(new OatList<>("team", Model.ofList(TEAM), Person::name).setOnClick((target, person) -> clicked.add(person.name())));

        // when
        tester.clickLink(SECOND_ROW_LINK);

        // then
        assertThat(clicked).containsExactly("Alan Turing");
    }

    @Test
    void givenRowsThatCantBeSerialized_whenThePageIsSerialized_thenItIsAsTheRowsAreNotKeptWithIt() {
        // given: such as JPA entities
        tester.startComponentInPage(things(clicked));

        // when
        Throwable thrown = catchThrowable(() -> WicketObjects.cloneObject(tester.getLastRenderedPage()));

        // then
        assertThat(thrown).isNull();
    }

    @Test
    void givenRowsThatCantBeSerializedOnAPageThatWas_whenARowIsClicked_thenTheRowIsReadAgainThroughItsModel() {
        // given
        tester.startComponentInPage(things(clicked));
        WicketObjects.cloneObject(tester.getLastRenderedPage());

        // when
        tester.clickLink(FIRST_ROW_LINK.replace("team:", "things:"));

        // then
        assertThat(clicked).containsExactly("First");
    }

    @Test
    void givenNoRowsAndAnEmptyState_whenRendered_thenTheEmptyStateShowsInsteadOfTheList() {
        // given
        OatList<Person> team = new OatList<>("team", Model.ofList(new ArrayList<Person>()), Person::name)
                .setEmptyState(id -> new Label(id, "Nobody here"));

        // when
        tester.startComponentInPage(team);

        // then
        assertThat(tags("list")).isEmpty();
        assertThat(tester.getTagByWicketId("empty").getValue()).isEqualTo("Nobody here");
    }

    @Test
    void givenAnEmptyListThatGotARow_whenRenderedAgain_thenTheRowShowsAndTheEmptyStateIsGone() {
        // given
        IModel<List<Person>> people = Model.ofList(new ArrayList<>());
        OatList<Person> team = new OatList<>("team", people, Person::name).setEmptyState(id -> new Label(id, "Nobody here"));
        tester.startComponentInPage(team);
        people.getObject().add(TEAM.get(0));

        // when
        tester.startComponentInPage(team);

        // then
        assertThat(tags("rows")).hasSize(1);
        assertThat(tags("empty")).isEmpty();
    }

    @Test
    void givenRowsThatCountTheirLoads_whenRenderedWithEveryPart_thenTheyAreLoadedOnce() {
        // given
        AtomicInteger loads = new AtomicInteger();
        OatList<Person> team = new OatList<>("team", () -> {
            loads.incrementAndGet();
            return TEAM;
        }, Person::name)
                .setSubtitle(Person::role)
                .setTrailing((id, person) -> new Label(id, person.map(Person::role)))
                .setEmptyState(id -> new Label(id, "Nobody here"));

        // when
        tester.startComponentInPage(team);

        // then
        assertThat(tags("rows")).hasSize(2);
        assertThat(loads).hasValue(1);
    }

    @Test
    void givenAPersonWithoutAName_whenRendered_thenTheTitleIsEmpty() {
        // given
        OatList<Person> guests = new OatList<>("team", Model.ofList(List.of(new Person(null, "Guest"))), Person::name);

        // when
        tester.startComponentInPage(guests);

        // then
        assertThat(tester.getTagByWicketId("title").getValue()).isEmpty();
    }

    @Test
    void givenNoListOfRowsAtAll_whenRendered_thenTheEmptyStateShows() {
        // given
        OatList<Person> team = new OatList<Person>("team", () -> null, Person::name).setEmptyState(id -> new Label(id, "Nobody here"));

        // when
        tester.startComponentInPage(team);

        // then
        assertThat(tags("list")).isEmpty();
        assertThat(tester.getTagByWicketId("empty").getValue()).isEqualTo("Nobody here");
    }

    @Test
    void givenAList_whenRendered_thenItHasAnIdSoAnAjaxRequestCanUpdateIt() {
        // given
        OatList<Person> team = new OatList<>("team", Model.ofList(TEAM), Person::name);

        // when
        tester.startComponentInPage(team);

        // then
        assertThat(tester.getTagByWicketId("team").getAttribute("id")).isNotBlank();
    }

    @Test
    void givenReusedRowsAndThePersonInTheFirstRowRemoved_whenRenderedAgain_thenEachRowShowsItsOwnPerson() {
        // given
        IModel<List<Person>> people = Model.ofList(new ArrayList<>(TEAM));
        OatList<Person> team = new OatList<>("team", people, Person::name)
                .setTrailing((id, person) -> new Label(id, person.map(Person::name)))
                .setReuseItems(true);
        tester.startComponentInPage(team);
        people.getObject().remove(0);

        // when
        tester.startComponentInPage(team);

        // then
        assertThat(tags("title")).extracting(TagTester::getValue).containsExactly("Alan Turing");
        assertThat(tags("trailing")).extracting(TagTester::getValue).containsExactly("Alan Turing");
    }

    @Test
    void givenAPartWithAnotherIdThanItIsGiven_whenTheRowsRender_thenItFailsNamingTheIdToUse() {
        // given
        OatList<Person> team = new OatList<>("team", Model.ofList(TEAM), Person::name).setTrailing((id, person) -> new Label("badge", "Team"));

        // when
        Throwable thrown = catchThrowable(() -> tester.startComponentInPage(team));

        // then: thrown while the rows render, so Wicket wraps it
        assertThat(thrown).hasStackTraceContaining("passed to the factory (\"trailing\")");
    }

    @Test
    void givenAnEmptyStateWithAnotherIdThanItIsGiven_whenSet_thenItIsRejectedNamingTheIdToUse() {
        // given
        OatList<Person> team = new OatList<>("team", Model.ofList(TEAM), Person::name);

        // when
        Throwable thrown = catchThrowable(() -> team.setEmptyState(id -> new Label("nobody", "Nobody here")));

        // then
        assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("\"empty\"");
    }

    /** Two rows that can't be serialized, such as JPA entities; their action adds to a list it can serialize, not to this test. */
    private static OatList<Entity> things(List<String> clicked) {
        return new OatList<>("things", () -> List.of(new Entity("First"), new Entity("Second")), entity -> entity.name)
                .setOnClick((target, entity) -> clicked.add(entity.name));
    }

    private List<TagTester> tags(String wicketId) {
        return TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "wicket:id", wicketId, false);
    }

    record Person(String name, String role) implements Serializable {
    }

    /** A row type that can't be serialized, such as a JPA entity. */
    static final class Entity {

        final String name;

        Entity(String name) {
            this.name = name;
        }
    }
}
