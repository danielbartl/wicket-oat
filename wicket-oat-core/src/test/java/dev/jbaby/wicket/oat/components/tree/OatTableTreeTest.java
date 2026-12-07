package dev.jbaby.wicket.oat.components.tree;

import org.apache.wicket.extensions.markup.html.repeater.data.table.IColumn;
import org.apache.wicket.extensions.markup.html.repeater.data.table.LambdaColumn;
import org.apache.wicket.extensions.markup.html.repeater.tree.table.TreeColumn;
import org.apache.wicket.model.Model;
import org.apache.wicket.util.tester.WicketTester;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

/** OatTableTree: a tree as the rows of a table, its first column the tree, paging over Ajax. */
class OatTableTreeTest {

    private static final String DOCUMENTS_JUNCTION = "tree:table:body:rows:1:cells:1:cell:junction";

    private final WicketTester tester = new WicketTester();

    @BeforeEach
    void inEnglish() {
        tester.getSession().setLocale(Locale.US);
    }

    @Test
    void givenAFolderAndAnItemsColumn_whenRendered_thenTheRootIsARowUnderTheirHeaders() {
        // given
        OatTableTree<Folder, String> folders = foldersWithItems();

        // when
        tester.startComponentInPage(folders);

        // then
        assertThat(tester.getLastResponseAsString())
                .contains("oat-table-tree").contains(">Documents<")
                .contains(">Folder<").contains(">Items<");
    }

    @Test
    void givenTheRootsRow_whenItsButtonIsClicked_thenItsFoldersShowAsRowsAndTheFocusIsKeptOnTheButton() {
        // given
        tester.startComponentInPage(foldersWithItems());

        // when
        tester.clickLink(DOCUMENTS_JUNCTION);

        // then
        assertThat(tester.getLastResponseAsString())
                .contains(">Invoices<").contains(">Contracts<")
                .contains(".oat-junction").contains("focus()");
    }

    @Test
    void givenThreeRowsTwoAPageWithoutSorting_whenRendered_thenTheThirdRowIsOnTheNextPage() {
        // given
        OatTableTree<Folder, String> folders = twoRowsAPage();
        tester.startComponentInPage(folders);
        tester.clickLink(DOCUMENTS_JUNCTION); // Documents, Invoices, Contracts

        // when
        tester.startComponentInPage(folders);

        // then
        assertThat(tester.getLastResponseAsString()).contains(">Invoices<").doesNotContain(">Contracts<");
    }

    @Test
    void givenThreeRowsTwoAPageWithoutSorting_whenNextIsClicked_thenTheTableIsUpdatedByItsIdShowingTheThirdRow() {
        // given: no sortable header gives the table its id, as the folders can't be sorted
        OatTableTree<Folder, String> folders = twoRowsAPage();
        tester.startComponentInPage(folders);
        tester.clickLink(DOCUMENTS_JUNCTION);
        tester.startComponentInPage(folders);
        String tableId = tester.getTagByWicketId("table").getAttribute("id");

        // when
        tester.clickLink("tree:table:bottomToolbars:toolbars:3:span:navigator:next");

        // then
        assertThat(tester.getLastResponseAsString()).contains("<component id=\"" + tableId + "\"").contains(">Contracts<");
    }

    private static OatTableTree<Folder, String> foldersWithItems() {
        List<IColumn<Folder, String>> columns = List.of(
                new TreeColumn<>(Model.of("Folder")),
                new LambdaColumn<>(Model.of("Items"), (Folder folder) -> folder.children().size()));
        return new OatTableTree<>("tree", columns, new Folder.Provider(), 20).setLabel(Folder::name);
    }

    private static OatTableTree<Folder, String> twoRowsAPage() {
        List<IColumn<Folder, String>> columns = List.of(new TreeColumn<>(Model.of("Folder")));
        return new OatTableTree<>("tree", columns, new Folder.Provider(), 2).setLabel(Folder::name);
    }
}
