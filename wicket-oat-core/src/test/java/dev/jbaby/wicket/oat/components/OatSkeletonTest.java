package dev.jbaby.wicket.oat.components;

import dev.jbaby.wicket.oat.behaviors.SkeletonBehavior;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** OatSkeleton: a placeholder shape shown while content loads. */
class OatSkeletonTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenABoxShape_whenRendered_thenItIsASkeletonBox() {
        // given
        OatSkeleton skeleton = new OatSkeleton("skeleton", SkeletonBehavior.Shape.BOX);

        // when
        tester.startComponentInPage(skeleton);

        // then
        assertThat(tester.getTagByWicketId("skeleton").getAttribute("class")).contains("skeleton box");
    }
}
