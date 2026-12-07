package dev.jbaby.wicket.oat.components;

import org.apache.wicket.model.Model;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/** MenuItem: a link to a page in a menu, or a group of such links; either with an optional badge. */
class MenuItemTest {

    private static final MenuItem HOME = MenuItem.of("Home", MenuGroupsPage.class);

    @Test
    void givenALink_whenAskedWhetherItIsAGroup_thenItIsNot() {
        // given
        MenuItem link = MenuItem.of("Home", MenuGroupsPage.class);

        // when
        boolean group = link.isGroup();

        // then
        assertThat(group).isFalse();
    }

    @Test
    void givenAGroupOfLinks_whenAskedWhetherItIsAGroup_thenItIs() {
        // given
        MenuItem sales = MenuItem.group("Sales", HOME);

        // when
        boolean group = sales.isGroup();

        // then
        assertThat(group).isTrue();
    }

    @Test
    void givenAGroup_whenPutInAnotherGroup_thenItIsRejected() {
        // given
        MenuItem group = MenuItem.group("Sales", HOME);

        // when
        Throwable thrown = catchThrowable(() -> MenuItem.group("Nested", group));

        // then
        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void givenNoLinks_whenMadeAGroup_thenItIsRejected() {
        // given: a group's name alone

        // when
        Throwable thrown = catchThrowable(() -> MenuItem.group("Empty"));

        // then
        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void givenAGroup_whenGivenABadge_thenItIsRejected() {
        // given
        MenuItem group = MenuItem.group("Sales", HOME);

        // when
        Throwable thrown = catchThrowable(() -> group.withBadge("1"));

        // then
        assertThat(thrown).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void givenNoPage_whenMadeALink_thenItIsRejected() {
        // given: a label alone

        // when
        Throwable thrown = catchThrowable(() -> MenuItem.of("No page", null));

        // then
        assertThat(thrown).isInstanceOf(NullPointerException.class);
    }

    @Test
    void givenALinkMadeWithTheThreeArgumentConstructor_whenAskedForItsLinks_thenItHasNone() {
        // given
        MenuItem item = new MenuItem(Model.of("Home"), MenuGroupsPage.class, null);

        // when
        List<MenuItem> links = item.items();

        // then
        assertThat(links).isEmpty();
    }

    @Test
    void givenALinkMadeWithTheThreeArgumentConstructor_whenAskedForItsBadge_thenItHasNone() {
        // given
        MenuItem item = new MenuItem(Model.of("Home"), MenuGroupsPage.class, null);

        // when
        Object badge = item.badge();

        // then
        assertThat(badge).isNull();
    }
}
