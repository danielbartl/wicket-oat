package dev.jbaby.wicket.oat.components.tree;

import org.apache.wicket.extensions.markup.html.repeater.tree.ITreeProvider;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;

import java.io.Serializable;
import java.util.Iterator;
import java.util.List;

/** A folder and the folders in it. */
record Folder(String name, List<Folder> children) implements Serializable {

    /** Documents, with Invoices (2025 and 2026) and Contracts in it. */
    static final Folder DOCUMENTS = new Folder("Documents", new Folder("Invoices", new Folder("2025"), new Folder("2026")), new Folder("Contracts"));

    Folder(String name, Folder... children) {
        this(name, List.of(children));
    }

    /** The documents folder as a tree. */
    static final class Provider implements ITreeProvider<Folder> {

        @Override
        public Iterator<? extends Folder> getRoots() {
            return List.of(DOCUMENTS).iterator();
        }

        @Override
        public boolean hasChildren(Folder folder) {
            return !folder.children().isEmpty();
        }

        @Override
        public Iterator<? extends Folder> getChildren(Folder folder) {
            return folder.children().iterator();
        }

        @Override
        public IModel<Folder> model(Folder folder) {
            return Model.of(folder);
        }

        @Override
        public void detach() {
        }
    }
}
