package dev.jbaby.wicket.oat.components.tree;

import org.apache.wicket.util.tester.TagTester;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

/** OatTree: nested items, each folder with a button to expand or collapse it, and a label to select it by. */
class OatTreeTest {

    private static final String DOCUMENTS = "tree:subtree:branches:1:node";

    private final WicketTester tester = new WicketTester();
    private final List<String> selected = new ArrayList<>();

    @BeforeEach
    void inEnglish() {
        tester.getSession().setLocale(Locale.US);
    }

    @Test
    void givenAFolderTree_whenRendered_thenOnlyTheRootShowsWithACollapsedButtonNamedToExpandIt() {
        // given
        OatTree<Folder> folders = folders();

        // when
        tester.startComponentInPage(folders);

        // then
        assertThat(tester.getLastResponseAsString()).contains("class=\"oat-tree\"").contains(">Documents<").doesNotContain(">Invoices<");
        TagTester junction = TagTester.createTagByAttribute(tester.getLastResponseAsString(), "class", "oat-junction oat-junction-collapsed");
        assertThat(junction.getName()).isEqualTo("button");
        assertThat(junction.getAttribute("aria-expanded")).isEqualTo("false");
        assertThat(junction.getAttribute("aria-label")).isEqualTo("Expand Documents");
    }

    @Test
    void givenTheRoot_whenItsButtonIsClicked_thenItsFoldersShowAndTheButtonIsNamedToCollapseIt() {
        // given
        tester.startComponentInPage(folders());

        // when
        tester.clickLink(DOCUMENTS + ":junction");

        // then
        assertThat(tester.getLastResponseAsString())
                .contains(">Invoices<").contains(">Contracts<")
                .contains("aria-label=\"Collapse Documents\"");
    }

    @Test
    void givenAnEmptyFolderShown_whenRendered_thenItsButtonIsALeafHiddenFromScreenReaders() {
        // given
        tester.startComponentInPage(folders());

        // when
        tester.clickLink(DOCUMENTS + ":junction");

        // then
        assertThat(tester.getLastResponseAsString()).contains("class=\"oat-junction oat-junction-leaf\"");
    }

    @Test
    void givenAFolder_whenItsLabelIsClicked_thenOnSelectGetsItAndItIsMarkedAsTheCurrentOne() {
        // given
        tester.startComponentInPage(folders());

        // when
        tester.clickLink(DOCUMENTS + ":content:link");

        // then
        assertThat(selected).containsExactly("Documents");
        assertThat(tester.getLastResponseAsString()).contains("aria-current=\"true\"");
    }

    private OatTree<Folder> folders() {
        return new OatTree<>("tree", new Folder.Provider())
                .setLabel(Folder::name)
                .setIcon(folder -> folder.children().isEmpty() ? "file" : "folder")
                .setOnSelect((target, folder) -> selected.add(folder.name()));
    }
}
