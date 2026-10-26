package dev.jbaby.wicket.oat.components;

import dev.jbaby.wicket.oat.OatVariant;
import dev.jbaby.wicket.oat.Oat;
import dev.jbaby.wicket.oat.behaviors.SkeletonBehavior;
import dev.jbaby.wicket.oat.behaviors.SpinnerBehavior;
import org.apache.wicket.MarkupContainer;
import org.apache.wicket.markup.IMarkupResourceStreamProvider;
import org.apache.wicket.markup.Markup;
import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.resource.IResourceStream;
import org.apache.wicket.util.resource.StringResourceStream;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

class GeneralComponentsTest {
    private WicketTester tester;

    @BeforeEach
    void setUp() {
        tester = new WicketTester();
    }

    @Test
    void testOatBadge() {
        OatBadge badge = new OatBadge("badge", Model.of("New"), OatVariant.SUCCESS);
        tester.startComponentInPage(badge);
        TagTester tag = tester.getTagByWicketId("badge");
        assertThat(tag.getAttribute("class")).contains("badge");
        assertThat(tag.getAttribute("data-variant")).isEqualTo("success");
        tester.assertLabel("badge", "New");
    }

    @Test
    void testOatBadgeOutline() {
        OatBadge badge = new OatBadge("badge", Model.of("New"), OatVariant.SECONDARY);
        badge.setOutline(true);
        tester.startComponentInPage(badge);
        TagTester tag = tester.getTagByWicketId("badge");
        assertThat(tag.getAttribute("class")).contains("outline");
        assertThat(tag.getAttribute("data-variant")).isEqualTo("secondary");
    }

    @Test
    void testOatAvatar() {
        OatAvatar avatar = new OatAvatar("avatar", Model.of("https://example.com/img.png"), Model.of("JB"), OatAvatar.Size.DEFAULT);
        tester.startComponentInPage(avatar);
        TagTester container = tester.getTagByWicketId("container");
        assertThat(container.getName()).isEqualTo("figure");
        assertThat(container.getAttribute("data-variant")).isEqualTo("avatar");
        TagTester img = tester.getTagByWicketId("img");
        assertThat(img.getAttribute("src")).isEqualTo("https://example.com/img.png");
    }

    @Test
    void testOatAvatarInitialsAndSize() {
        OatAvatar avatar = new OatAvatar("avatar", null, Model.of("JB"), OatAvatar.Size.LARGE);
        tester.startComponentInPage(avatar);
        TagTester container = tester.getTagByWicketId("container");
        assertThat(container.getAttribute("class")).contains("large");
        tester.assertInvisible("avatar:container:img");
        tester.assertLabel("avatar:container:initials", "JB");
    }

    @Test
    void anAvatarsPictureCoversItsInitialsWhichScreenReadersRead() {
        tester.startComponentInPage(new OatAvatar("avatar", Model.of("/ada.png"), Model.of("AL"), OatAvatar.Size.DEFAULT));

        assertThat(tester.getTagByWicketId("img").getAttribute("alt")).isEmpty();
        tester.assertLabel("avatar:container:initials", "AL");
    }

    @Test
    void anAvatarWithAPictureOnlyHasNoInitials() {
        tester.startComponentInPage(new OatAvatar("avatar", Model.of("/ada.png")));

        assertThat(tester.getTagByWicketId("img").getAttribute("alt")).isNull();
        tester.assertInvisible("avatar:container:initials");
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

    @Test
    void onlyAnAvatarWithAPictureLoadsTheScriptThatHidesAFailedOne() {
        tester.startPage(new AvatarPage(new OatAvatar("avatar", Model.of("/ada.png"), Model.of("AL"), OatAvatar.Size.DEFAULT)));
        assertThat(tester.getLastResponseAsString()).contains("wicket-oat.js");

        tester.startPage(new AvatarPage(new OatAvatar("avatar", "AL")));
        assertThat(tester.getLastResponseAsString()).doesNotContain("wicket-oat.js");
    }

    @Test
    void aBlankPictureUrlIsNoPicture() {
        tester.startPage(new AvatarPage(new OatAvatar("avatar", Model.of(" "), Model.of("AL"), OatAvatar.Size.DEFAULT)));

        tester.assertInvisible("avatar:container:img");
        tester.assertLabel("avatar:container:initials", "AL");
        assertThat(tester.getLastResponseAsString()).doesNotContain("wicket-oat.js");
    }

    @Test
    void anAvatarReadsItsModelsOncePerRender() {
        AtomicInteger pictureReads = new AtomicInteger();
        AtomicInteger initialsReads = new AtomicInteger();
        tester.startPage(new AvatarPage(new OatAvatar("avatar", () -> {
            pictureReads.incrementAndGet();
            return "/ada.png";
        }, () -> {
            initialsReads.incrementAndGet();
            return "AL";
        }, OatAvatar.Size.DEFAULT)));

        assertThat(pictureReads).hasValue(1);
        assertThat(initialsReads).hasValue(1);
    }

    @Test
    void anAvatarFollowsItsModelsOnEveryRender() {
        Model<String> picture = Model.of((String) null);
        Model<String> initials = Model.of("AL");
        OatAvatar avatar = OatAvatar.initials("avatar", initials);
        OatAvatar withPicture = new OatAvatar("avatar", picture, initials, OatAvatar.Size.DEFAULT);
        tester.startComponentInPage(withPicture);
        tester.assertInvisible("avatar:container:img");

        picture.setObject("/grace.png");
        initials.setObject("GH");
        tester.startComponentInPage(withPicture);

        assertThat(tester.getTagByWicketId("img").getAttribute("src")).isEqualTo("/grace.png");
        tester.assertLabel("avatar:container:initials", "GH");
        tester.startComponentInPage(avatar);
        tester.assertLabel("avatar:container:initials", "GH");
    }

    @Test
    void initialsComeFromTheFirstAndLastWordOfAName() {
        assertThat(OatAvatar.initialsOf("Jordan Lee")).isEqualTo("JL");
        assertThat(OatAvatar.initialsOf(" ada  augusta lovelace ")).isEqualTo("AL");
        assertThat(OatAvatar.initialsOf("ada")).isEqualTo("A");
        assertThat(OatAvatar.initialsOf(" ")).isEqualTo("?");
        assertThat(OatAvatar.initialsOf(null)).isEqualTo("?");
        // Any space, and characters outside the Basic Multilingual Plane, kept whole
        assertThat(OatAvatar.initialsOf("山田\u3000太郎")).isEqualTo("山太");
        assertThat(OatAvatar.initialsOf("\u00a0Ada\u00a0Lovelace\u00a0")).isEqualTo("AL");
        assertThat(OatAvatar.initialsOf("\ud842\udfb7田 太郎")).isEqualTo("\ud842\udfb7太");
    }

    @Test
    void testOatAvatarGroup() {
        List<String> data = List.of("JD", "AS");
        OatAvatarGroup<String> group = new OatAvatarGroup<String>("group", Model.ofList(data)) {
            @Override
            protected void populateItem(ListItem<String> item) {
                item.add(new Label("label", item.getModelObject()));
            }
        };
        tester.startComponentInPage(group, Markup.of(
                "<figure wicket:id=\"group\" data-variant=\"avatar\" role=\"group\"><figure wicket:id=\"avatars\"><span wicket:id=\"label\"></span></figure></figure>"));
        TagTester tag = tester.getTagByWicketId("group");
        assertThat(tag.getAttribute("role")).isEqualTo("group");
        tester.assertLabel("group:avatars:0:label", "JD");
    }

    @Test
    void testOatAvatarGroupFactoryWithSize() {
        List<String> data = List.of("JD");
        OatAvatarGroup<String> group = Oat.Components.avatarGroup("group", Model.ofList(data), OatAvatarGroup.Size.LARGE,
                (item, value) -> item.add(new Label("label", value)));
        tester.startComponentInPage(group, Markup.of(
                "<figure wicket:id=\"group\"><figure wicket:id=\"avatars\"><span wicket:id=\"label\"></span></figure></figure>"));
        TagTester tag = tester.getTagByWicketId("group");
        assertThat(tag.getAttribute("class")).contains("large");
    }

    @Test
    void testOatCard() {
        OatCard card = new OatCard("card");
        tester.startComponentInPage(card);
        TagTester tag = tester.getTagByWicketId("card");
        assertThat(tag.getAttribute("class")).contains("card");
    }

    @Test
    void testOatButtonGroup() {
        OatButtonGroup<String> group = new OatButtonGroup<String>("group", Model.ofList(List.of("Left", "Right"))) {
            @Override
            protected void populateItem(ListItem<String> item) {
                item.add(new Label("button", item.getModelObject()));
            }
        };
        tester.startComponentInPage(group, Markup.of(
                "<menu wicket:id=\"group\"><li wicket:id=\"items\"><button wicket:id=\"button\"></button></li></menu>"));
        TagTester tag = tester.getTagByWicketId("group");
        assertThat(tag.getName()).isEqualTo("menu");
        assertThat(tag.getAttribute("class")).contains("buttons");
        // A list, as its <li>s need one (role="group" took that away)
        assertThat(tag.getAttribute("role")).isNull();
        TagTester item = tester.getTagByWicketId("items");
        assertThat(item.getName()).isEqualTo("li");
        tester.assertLabel("group:items:0:button", "Left");
    }

    @Test
    void testOatProgress() {
        OatProgress progress = new OatProgress("progress", 50);
        tester.startComponentInPage(progress, Markup.of("<progress wicket:id=\"progress\"></progress>"));
        TagTester tag = tester.getTagByWicketId("progress");
        assertThat(tag.getName()).isEqualTo("progress");
        assertThat(tag.getAttribute("value")).isEqualTo("50");
    }

    @Test
    void testOatMeter() {
        OatMeter meter = new OatMeter("meter", 75);
        tester.startComponentInPage(meter, Markup.of("<meter wicket:id=\"meter\"></meter>"));
        TagTester tag = tester.getTagByWicketId("meter");
        assertThat(tag.getName()).isEqualTo("meter");
        assertThat(tag.getAttribute("value")).isEqualTo("75");
    }

    @Test
    void testOatSpinner() {
        OatSpinner spinner = new OatSpinner("spinner");
        tester.startComponentInPage(spinner);
        TagTester tag = tester.getTagByWicketId("spinner");
        assertThat(tag.getAttribute("aria-busy")).isEqualTo("true");
    }

    @Test
    void testOatProgressFactoryWithMax() {
        OatProgress progress = new OatProgress("progress", Model.of(50), Model.of(200));
        tester.startComponentInPage(progress, Markup.of("<progress wicket:id=\"progress\"></progress>"));
        TagTester tag = tester.getTagByWicketId("progress");
        assertThat(tag.getAttribute("value")).isEqualTo("50");
        assertThat(tag.getAttribute("max")).isEqualTo("200");
    }

    @Test
    void testOatMeterFactoryFull() {
        OatMeter meter = new OatMeter("meter", Model.of(5), Model.of(0), Model.of(10), Model.of(2), Model.of(8), Model.of(6));
        tester.startComponentInPage(meter, Markup.of("<meter wicket:id=\"meter\"></meter>"));
        TagTester tag = tester.getTagByWicketId("meter");
        assertThat(tag.getAttribute("low")).isEqualTo("2");
        assertThat(tag.getAttribute("high")).isEqualTo("8");
        assertThat(tag.getAttribute("optimum")).isEqualTo("6");
    }

    @Test
    void testOatSpinnerFactoryWithModel() {
        OatSpinner spinner = new OatSpinner("spinner", Model.of(SpinnerBehavior.Size.LARGE));
        tester.startComponentInPage(spinner);
        TagTester tag = tester.getTagByWicketId("spinner");
        assertThat(tag.getAttribute("data-spinner")).isEqualTo("large");
    }

    @Test
    void testOatSkeleton() {
        OatSkeleton skeleton = new OatSkeleton("skeleton", SkeletonBehavior.Shape.BOX);
        tester.startComponentInPage(skeleton);
        TagTester tag = tester.getTagByWicketId("skeleton");
        assertThat(tag.getAttribute("class")).contains("skeleton box");
    }
}
