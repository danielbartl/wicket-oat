package dev.jbaby.wicket.oat.components;

import org.apache.wicket.MarkupContainer;
import org.apache.wicket.markup.IMarkupResourceStreamProvider;
import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.resource.IResourceStream;
import org.apache.wicket.util.resource.StringResourceStream;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

/** OatAvatar: a person's picture in a circle, with their initials beneath it for screen readers and as a fallback. */
class OatAvatarTest {

    private final WicketTester tester = new WicketTester();

    @Test
    void givenAPicture_whenRendered_thenItIsAFigureInOatsAvatarStyleShowingThePicture() {
        // given
        OatAvatar avatar = new OatAvatar("avatar", Model.of("https://example.com/img.png"), Model.of("JB"), OatAvatar.Size.DEFAULT);

        // when
        tester.startComponentInPage(avatar);

        // then
        TagTester container = tester.getTagByWicketId("container");
        assertThat(container.getName()).isEqualTo("figure");
        assertThat(container.getAttribute("data-variant")).isEqualTo("avatar");
        assertThat(tester.getTagByWicketId("img").getAttribute("src")).isEqualTo("https://example.com/img.png");
    }

    @Test
    void givenInitialsWithoutAPictureInALargeSize_whenRendered_thenItShowsTheInitialsLarge() {
        // given
        OatAvatar avatar = new OatAvatar("avatar", null, Model.of("JB"), OatAvatar.Size.LARGE);

        // when
        tester.startComponentInPage(avatar);

        // then
        assertThat(tester.getTagByWicketId("container").getAttribute("class")).contains("large");
        assertThat(tester.getTagByWicketId("img")).isNull();
        assertThat(tester.getTagByWicketId("initials").getValue()).isEqualTo("JB");
    }

    @Test
    void givenAPictureAndInitials_whenRendered_thenThePictureIsDecorativeAndScreenReadersReadTheInitials() {
        // given
        OatAvatar avatar = new OatAvatar("avatar", Model.of("/ada.png"), Model.of("AL"), OatAvatar.Size.DEFAULT);

        // when
        tester.startComponentInPage(avatar);

        // then
        assertThat(tester.getTagByWicketId("img").getAttribute("alt")).isEmpty();
        assertThat(tester.getTagByWicketId("initials").getValue()).isEqualTo("AL");
    }

    @Test
    void givenOnlyAPicture_whenRendered_thenThereAreNoInitialsAndThePictureIsNotMarkedDecorative() {
        // given
        OatAvatar avatar = new OatAvatar("avatar", Model.of("/ada.png"));

        // when
        tester.startComponentInPage(avatar);

        // then
        assertThat(tester.getTagByWicketId("img").getAttribute("alt")).isNull();
        assertThat(tester.getTagByWicketId("initials")).isNull();
    }

    @Test
    void givenAPicture_whenThePageRenders_thenItLoadsTheScriptThatHidesAPictureThatFailedToLoad() {
        // given
        OatAvatar avatar = new OatAvatar("avatar", Model.of("/ada.png"), Model.of("AL"), OatAvatar.Size.DEFAULT);

        // when
        tester.startPage(new AvatarPage(avatar));

        // then
        assertThat(tester.getLastResponseAsString()).contains("wicket-oat.js");
    }

    @Test
    void givenOnlyInitials_whenThePageRenders_thenItLoadsNoScript() {
        // given
        OatAvatar avatar = new OatAvatar("avatar", "AL");

        // when
        tester.startPage(new AvatarPage(avatar));

        // then
        assertThat(tester.getLastResponseAsString()).doesNotContain("wicket-oat.js");
    }

    @Test
    void givenABlankPictureUrl_whenThePageRenders_thenItShowsTheInitialsAsIfThereWereNoPicture() {
        // given
        OatAvatar avatar = new OatAvatar("avatar", Model.of(" "), Model.of("AL"), OatAvatar.Size.DEFAULT);

        // when
        tester.startPage(new AvatarPage(avatar));

        // then
        assertThat(tester.getTagByWicketId("img")).isNull();
        assertThat(tester.getTagByWicketId("initials").getValue()).isEqualTo("AL");
        assertThat(tester.getLastResponseAsString()).doesNotContain("wicket-oat.js");
    }

    @Test
    void givenModelsThatCountTheirLoads_whenThePageRenders_thenEachIsLoadedOnce() {
        // given
        AtomicInteger pictureLoads = new AtomicInteger();
        AtomicInteger initialsLoads = new AtomicInteger();
        OatAvatar avatar = new OatAvatar("avatar", () -> {
            pictureLoads.incrementAndGet();
            return "/ada.png";
        }, () -> {
            initialsLoads.incrementAndGet();
            return "AL";
        }, OatAvatar.Size.DEFAULT);

        // when
        tester.startPage(new AvatarPage(avatar));

        // then
        assertThat(pictureLoads).hasValue(1);
        assertThat(initialsLoads).hasValue(1);
    }

    @Test
    void givenAnAvatarRenderedWithoutAPicture_whenItsModelsChangeAndItRendersAgain_thenItShowsTheNewPictureAndInitials() {
        // given
        Model<String> picture = Model.of((String) null);
        Model<String> initials = Model.of("AL");
        OatAvatar avatar = new OatAvatar("avatar", picture, initials, OatAvatar.Size.DEFAULT);
        tester.startComponentInPage(avatar);
        picture.setObject("/grace.png");
        initials.setObject("GH");

        // when
        tester.startComponentInPage(avatar);

        // then
        assertThat(tester.getTagByWicketId("img").getAttribute("src")).isEqualTo("/grace.png");
        assertThat(tester.getTagByWicketId("initials").getValue()).isEqualTo("GH");
    }

    @Test
    void givenAnInitialsAvatarWhoseModelChanged_whenRendered_thenItShowsTheNewInitials() {
        // given
        Model<String> initials = Model.of("AL");
        OatAvatar avatar = OatAvatar.initials("avatar", initials);
        initials.setObject("GH");

        // when
        tester.startComponentInPage(avatar);

        // then
        assertThat(tester.getTagByWicketId("initials").getValue()).isEqualTo("GH");
    }

    @ParameterizedTest(name = "\"{0}\" -> {1}")
    @CsvSource(delimiter = '|', nullValues = "null", ignoreLeadingAndTrailingWhitespace = false, textBlock = """
            Jordan Lee|JL
            \sada  augusta lovelace\s|AL
            ada|A
            \s|?
            null|?
            山田　太郎|山太
             Ada Lovelace |AL
            𠮷田 太郎|𠮷太
            """)
    void givenAName_whenTakingItsInitials_thenTheyAreTheFirstLettersOfItsFirstAndLastWord(String name, String initials) {
        // given: the name and its initials, from the table above

        // when
        String taken = OatAvatar.initialsOf(name);

        // then
        assertThat(taken).isEqualTo(initials);
    }

    /** A page with a head, for header contributions. */
    public static class AvatarPage extends WebPage implements IMarkupResourceStreamProvider {

        public AvatarPage(OatAvatar avatar) {
            add(avatar);
        }

        @Override
        public IResourceStream getMarkupResourceStream(MarkupContainer container, Class<?> containerClass) {
            return new StringResourceStream("<html><head></head><body><div wicket:id='avatar'></div></body></html>");
        }
    }
}
