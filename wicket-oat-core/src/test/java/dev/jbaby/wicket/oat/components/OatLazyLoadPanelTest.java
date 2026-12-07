package dev.jbaby.wicket.oat.components;

import dev.jbaby.wicket.oat.Oat;
import dev.jbaby.wicket.oat.behaviors.SkeletonBehavior;
import org.apache.wicket.Component;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/** OatLazyLoadPanel: content that is slow to make, loaded right after the page shows, with skeletons in its place until then. */
class OatLazyLoadPanelTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenContentToLoad_whenThePageRenders_thenThreeLineSkeletonsShowInItsPlace() {
        // given
        OatLazyLoadPanel<Component> revenue = Oat.Components.lazyLoad("lazy", id -> new Label(id, "Revenue: 42"));

        // when
        tester.startComponentInPage(revenue);

        // then
        assertThat(skeletons()).hasSize(3).allMatch(skeleton -> "skeleton line".equals(skeleton.getAttribute("class")));
        assertThat(tester.getLastResponseAsString()).doesNotContain("Revenue");
    }

    @Test
    void givenContentToLoad_whenThePageRenders_thenItIsAskedForAfterATenthOfASecond() {
        // given
        OatLazyLoadPanel<Component> revenue = Oat.Components.lazyLoad("lazy", id -> new Label(id, "Revenue: 42"));

        // when
        tester.startComponentInPage(revenue);

        // then
        assertThat(tester.getLastResponse().getDocument()).contains("}, 100);");
    }

    @Test
    void givenSkeletonsShowing_whenTheContentIsAskedFor_thenItShowsInTheirPlace() {
        // given
        OatLazyLoadPanel<Component> revenue = Oat.Components.lazyLoad("lazy", id -> new Label(id, "Revenue: 42"));
        tester.startComponentInPage(revenue);

        // when
        tester.executeAllTimerBehaviors(tester.getLastRenderedPage());

        // then
        assertThat(tester.getLastResponseAsString()).contains("Revenue: 42");
        assertThat(revenue.isLoaded()).isTrue();
    }

    @Test
    void givenContentNotReadyYet_whenItIsAskedFor_thenItIsAskedForAgainEverySecondUntilItIs() {
        // given: not ten requests a second, each taking the page's lock, while a report runs
        tester.startComponentInPage(new ReportPanel("lazy"));

        // when
        tester.executeAllTimerBehaviors(tester.getLastRenderedPage());

        // then
        assertThat(tester.getLastResponseAsString()).contains("}, 1000);").doesNotContain("Report");
    }

    @Test
    void givenContentThatBecameReady_whenItIsAskedForAgain_thenItShows() {
        // given
        ReportPanel report = new ReportPanel("lazy");
        tester.startComponentInPage(report);
        tester.executeAllTimerBehaviors(tester.getLastRenderedPage());
        report.ready = true;

        // when
        tester.executeAllTimerBehaviors(tester.getLastRenderedPage());

        // then
        assertThat(tester.getLastResponseAsString()).contains("Report");
    }

    @Test
    void givenOneBoxAsThePlaceholder_whenThePageRenders_thenOneBoxSkeletonShows() {
        // given
        OatLazyLoadPanel<Component> chart = Oat.Components.lazyLoad("lazy", id -> new Label(id, "Chart"))
                .setPlaceholder(SkeletonBehavior.Shape.BOX, 1);

        // when
        tester.startComponentInPage(chart);

        // then
        assertThat(skeletons()).hasSize(1).allMatch(skeleton -> "skeleton box".equals(skeleton.getAttribute("class")));
    }

    @Test
    void givenNoSkeletons_whenSetAsThePlaceholder_thenItIsRejected() {
        // given
        OatLazyLoadPanel<Component> chart = Oat.Components.lazyLoad("lazy", id -> new Label(id, "Chart"));

        // when
        Throwable thrown = catchThrowable(() -> chart.setPlaceholder(SkeletonBehavior.Shape.LINE, 0));

        // then
        assertThat(thrown).isInstanceOf(IllegalArgumentException.class);
    }

    private List<TagTester> skeletons() {
        return TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "role", "status", false);
    }

    /** Content made in the background, such as a report; ready when the test says. */
    static final class ReportPanel extends OatLazyLoadPanel<Component> {

        boolean ready;

        ReportPanel(String id) {
            super(id);
        }

        @Override
        public Component getLazyLoadComponent(String id) {
            return new Label(id, "Report");
        }

        @Override
        protected boolean isContentReady() {
            return ready;
        }
    }
}
