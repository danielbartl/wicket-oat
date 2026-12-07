package dev.jbaby.wicket.oat.components;

import dev.jbaby.wicket.oat.Oat;
import org.apache.wicket.markup.Markup;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** OatAvatarGroup: avatars side by side, each overlapping the next. */
class OatAvatarGroupTest {

    private static final String GROUP = "<figure wicket:id='group' data-variant='avatar' role='group'>"
            + "<figure wicket:id='avatars'><span wicket:id='label'></span></figure></figure>";

    private final WicketTester tester = new WicketTester();

    @Test
    void givenAListOfPeople_whenRendered_thenEachIsAnAvatarInAGroup() {
        // given
        OatAvatarGroup<String> group = new OatAvatarGroup<String>("group", Model.ofList(List.of("JD", "AS"))) {
            @Override
            protected void populateItem(ListItem<String> item) {
                item.add(new Label("label", item.getModelObject()));
            }
        };

        // when
        tester.startComponentInPage(group, Markup.of(GROUP));

        // then
        assertThat(tester.getTagByWicketId("group").getAttribute("role")).isEqualTo("group");
        assertThat(tester.getTagsByWicketId("label").get(0).getValue()).isEqualTo("JD");
        assertThat(tester.getTagsByWicketId("label").get(1).getValue()).isEqualTo("AS");
    }

    @Test
    void givenALargeGroupMadeByTheOatFacade_whenRendered_thenItHasOatsLargeClass() {
        // given
        OatAvatarGroup<String> group = Oat.Components.avatarGroup("group", Model.ofList(List.of("JD")), OatAvatarGroup.Size.LARGE,
                (item, initials) -> item.add(new Label("label", initials)));

        // when
        tester.startComponentInPage(group, Markup.of(GROUP));

        // then
        assertThat(tester.getTagByWicketId("group").getAttribute("class")).contains("large");
    }
}
