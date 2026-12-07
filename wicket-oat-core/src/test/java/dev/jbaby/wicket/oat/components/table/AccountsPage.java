package dev.jbaby.wicket.oat.components.table;

import dev.jbaby.wicket.oat.components.OatDataTable;
import org.apache.wicket.MarkupContainer;
import org.apache.wicket.extensions.markup.html.repeater.data.table.IColumn;
import org.apache.wicket.extensions.markup.html.repeater.data.table.LambdaColumn;
import org.apache.wicket.extensions.markup.html.repeater.util.SortableDataProvider;
import org.apache.wicket.markup.IMarkupResourceStreamProvider;
import org.apache.wicket.markup.html.WebPage;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.apache.wicket.model.util.SetModel;
import org.apache.wicket.util.resource.IResourceStream;
import org.apache.wicket.util.resource.StringResourceStream;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Accounts ACME, Globex and Initech, two to a page, loaded as new instances in every request as JPA entities are:
 * selected and expanded by their ids, with an Archive bulk action.
 */
public class AccountsPage extends WebPage implements IMarkupResourceStreamProvider {

    /** Like a JPA entity: no equals, and a new instance every time it is loaded. */
    public static final class Account implements Serializable {

        final long id;
        final String name;

        Account(long id, String name) {
            this.id = id;
            this.name = name;
        }

        long getId() {
            return id;
        }
    }

    /** The "database": names by id. */
    public final Map<Long, String> database = new LinkedHashMap<>();
    public final IModel<Set<Long>> selectedIds = new SetModel<>(new HashSet<>());
    public final IModel<Set<Long>> expandedIds = new SetModel<>(new HashSet<>());
    public final List<String> log = new ArrayList<>();
    /** The keys the selection column loaded rows for. */
    public final List<Long> loaded = new ArrayList<>();
    /** Shows only the accounts whose name contains it. */
    public String filter = "";
    public final OatDataTable<Account, String> table;

    public AccountsPage() {
        this(false);
    }

    /** @param withLoader whether the selection column loads the selected rows by key */
    public AccountsPage(boolean withLoader) {
        database.put(1L, "ACME");
        database.put(2L, "Globex");
        database.put(3L, "Initech");
        List<IColumn<Account, String>> columns = new ArrayList<>();
        columns.add(withLoader
                ? new OatSelectionColumn<>(selectedIds, Account::getId, ids -> {
                    loaded.addAll(ids);
                    // An Iterable, as Spring Data's CrudRepository.findAllById returns
                    List<Account> found = ids.stream().filter(Objects::nonNull).sorted()
                            .map(id -> new Account(id, database.get(id))).toList();
                    return (Iterable<Account>) found::iterator;
                })
                : new OatSelectionColumn<>(selectedIds, Account::getId));
        columns.add(new OatRowDetailsColumn<>((id, account) -> new Label(id, () -> "Details of " + account.getObject().name),
                expandedIds, Account::getId));
        columns.add(new LambdaColumn<>(Model.of("Name"), (Account account) -> account.name));
        table = new OatDataTable<>("table", columns, new SortableDataProvider<Account, String>() {
            @Override
            public Iterator<? extends Account> iterator(long first, long count) {
                return database.entrySet().stream().filter(e -> e.getValue().contains(filter)).skip(first).limit(count)
                        .map(e -> new Account(e.getKey(), e.getValue())).iterator();
            }

            @Override
            public long size() {
                return database.values().stream().filter(name -> name.contains(filter)).count();
            }

            @Override
            public IModel<Account> model(Account object) {
                return Model.of(object);
            }
        }, 2);
        table.addBulkAction("Archive", (target, rows) -> log.add("archive " + rows.stream().map(a -> a.name).toList()));
        add(table);
    }

    @Override
    public IResourceStream getMarkupResourceStream(MarkupContainer container, Class<?> containerClass) {
        return new StringResourceStream("<html><body><div wicket:id='table'></div></body></html>");
    }
}
