package dev.jbaby.wicket.oat.components;

import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.Test;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** OatMessageList: messages such as comments, each with its author's avatar and name, its time and its text. */
class OatMessageListTest {

    private static final List<Comment> COMMENTS = List.of(
            new Comment("Jordan Lee", "Sent the invoice.\nCall back on Monday.", LocalDateTime.of(2026, 10, 9, 14, 5)),
            new Comment("ada", "<b>Done</b>", null));

    private final WicketTester tester = new WicketTester();

    @Test
    void givenTwoMessages_whenRendered_thenEachShowsItsAuthorsInitialsAndName() {
        // given
        OatMessageList<Comment> comments = listOf(COMMENTS);

        // when
        tester.startComponentInPage(comments);

        // then
        assertThat(values("initials")).containsExactly("JL", "A");
        assertThat(values("author")).containsExactly("Jordan Lee", "ada");
    }

    @Test
    void givenAMessageWithATimeAndOneWithout_whenRendered_thenOnlyTheFirstHasATime() {
        // given
        OatMessageList<Comment> comments = listOf(COMMENTS);

        // when
        tester.startComponentInPage(comments);

        // then
        assertThat(tags("time")).hasSize(1);
        assertThat(tester.getTagByWicketId("time").getAttribute("datetime")).isEqualTo("2026-10-09T14:05");
    }

    @Test
    void givenTextWithALineBreakAndMarkup_whenRendered_thenItShowsAsTextWithTheMarkupEscaped() {
        // given
        OatMessageList<Comment> comments = listOf(COMMENTS);

        // when
        tester.startComponentInPage(comments);

        // then
        assertThat(values("text")).containsExactly("Sent the invoice.\nCall back on Monday.", "&lt;b&gt;Done&lt;/b&gt;");
    }

    @Test
    void givenAvatarImages_whenRendered_thenTheAuthorsImageShows() {
        // given
        OatMessageList<Comment> comments = listOf(List.of(new Comment("Ada", "Hi", null))).setAvatar(comment -> "/avatars/ada.png");

        // when
        tester.startComponentInPage(comments);

        // then
        assertThat(tester.getTagByWicketId("img").getAttribute("src")).isEqualTo("/avatars/ada.png");
    }

    private static OatMessageList<Comment> listOf(List<Comment> comments) {
        return new OatMessageList<>("comments", Model.ofList(comments), Comment::author, Comment::text, Comment::at);
    }

    private List<TagTester> tags(String wicketId) {
        return TagTester.createTagsByAttribute(tester.getLastResponseAsString(), "wicket:id", wicketId, false);
    }

    private List<String> values(String wicketId) {
        return tags(wicketId).stream().map(TagTester::getValue).toList();
    }

    record Comment(String author, String text, LocalDateTime at) implements Serializable {
    }
}
