package dev.jbaby.wicket.oat.app.showcase;

import dev.jbaby.wicket.oat.OatVariant;
import dev.jbaby.wicket.oat.behaviors.ButtonBehavior;
import dev.jbaby.wicket.oat.components.OatButton;
import dev.jbaby.wicket.oat.components.OatConfirmDialog;
import dev.jbaby.wicket.oat.components.OatDialog;
import dev.jbaby.wicket.oat.components.OatDrawer;
import dev.jbaby.wicket.oat.components.OatDropdown;
import dev.jbaby.wicket.oat.components.OatPopover;
import dev.jbaby.wicket.oat.components.OatTabs;
import dev.jbaby.wicket.oat.components.form.OatDropdownChoice;
import dev.jbaby.wicket.oat.components.form.OatSwitch;
import dev.jbaby.wicket.oat.components.form.OatTextArea;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.markup.html.panel.Fragment;
import org.apache.wicket.model.Model;

import java.util.List;
import java.util.Locale;

/** The showcase's Overlays group: dialogs, menus, tabs, popovers and drawers. */
final class OverlaysScenarios {

    private OverlaysScenarios() {
    }

    static List<Scenario> all() {
        return List.of(
                Scenario.of("dialog", "OatDialog", "new OatDialog(id, header) · dialog.open(target)", """
                        <div wicket:id="delete"></div>""", c -> c.add(
                        new OatDialog("delete", "Open dialog", "Delete item?")
                                .setContent(new Label(OatDialog.CONTENT_ID, "This action cannot be undone."))
                                .setConfirmLabel(Model.of("Delete"))
                                .setConfirmVariant(OatVariant.DANGER))),

                Scenario.of("dropdown", "OatDropdown", "OatDropdown.of(id, trigger, items, label, onClick)", """
                        <div wicket:id="options"></div>""", c -> c.add(
                        OatDropdown.of("options", "Options", Model.ofList(List.of("Profile", "Settings", "Logout")),
                                item -> item, (target, item) -> {
                                }))),

                // OatTabs, switched in the browser, so the tabs also work on the website
                Scenario.of("tabs", "OatTabbedPanel / OatTabs", "OatTabs.of(id, tabs, (item, tab) -> ..., (item, tab) -> ...)", """
                        <ot-tabs wicket:id="settings">
                            <div wicket:id="tablist" role="tablist">
                                <button wicket:id="tabButtons" type="button" role="tab"><span wicket:id="label"></span></button>
                            </div>
                            <div wicket:id="tabPanels" role="tabpanel"><p wicket:id="text"></p></div>
                        </ot-tabs>""", c -> c.add(OatTabs.of("settings", Model.ofList(List.of("Account", "Password")),
                        (item, tab) -> item.add(new Label("label", tab)),
                        (item, tab) -> item.add(new Label("text", ("Account".equals(tab) ? "Manage your " : "Change your ")
                                + tab.toLowerCase(Locale.ROOT) + " here."))))).asBlock(),

                Scenario.of("confirm-dialog", "OatConfirmDialog", "confirm.ask(target, \"Delete invoice?\", detail, t -> ...)", """
                        <button wicket:id="delete"></button>
                        <div wicket:id="confirm"></div>""", c -> {
                    OatConfirmDialog confirm = new OatConfirmDialog("confirm");
                    confirm.setConfirmLabel(Model.of("Delete"));
                    c.add(confirm, OatButton.onClick("delete", "Delete INV-1042", target ->
                                    confirm.ask(target, "Delete INV-1042?", "This can't be undone.", t -> {
                                    }))
                            .setVariant(OatVariant.DANGER).setStyle(ButtonBehavior.Style.OUTLINE).setSize(ButtonBehavior.Size.SMALL));
                }),

                Scenario.of("popover", "OatPopover", "new OatPopover(id, \"Quick note\", id -> new NotePanel(id))", """
                        <div wicket:id="note"></div>
                        <wicket:fragment wicket:id="noteForm">
                            <form wicket:id="form" class="vstack gap-2">
                                <div wicket:id="text"></div>
                                <footer class="hstack justify-end"><button wicket:id="save"></button></footer>
                            </form>
                        </wicket:fragment>""", c -> {
                    OatPopover note = new OatPopover("note", "Quick note", id -> {
                        Fragment fragment = new Fragment(id, "noteForm", c);
                        Form<Void> form = new Form<>("form");
                        form.add(new OatTextArea<>("text", "Note", Model.of("")));
                        form.add(OatButton.onClick("save", "Save note", Scenarios.NOTHING));
                        return fragment.add(form);
                    });
                    c.add(note);
                }),

                Scenario.of("drawer", "OatDrawer", "new OatDrawer(id, \"Filters\", \"Filter orders\").setSide(OatDrawer.Side.END)", """
                        <div wicket:id="filters"></div>
                        <wicket:fragment wicket:id="fields">
                            <div class="vstack gap-4">
                                <div wicket:id="status"></div>
                                <div wicket:id="overdue"></div>
                            </div>
                        </wicket:fragment>""", c -> {
                    OatDrawer filters = new OatDrawer("filters", "Filters", "Filter orders").setSide(OatDrawer.Side.END);
                    filters.setContent(new Fragment(OatDialog.CONTENT_ID, "fields", c).add(
                                    new OatDropdownChoice<>("status", "Status", Model.of("Open"), Model.ofList(List.of("Open", "Paid", "Cancelled"))),
                                    new OatSwitch("overdue", "Overdue only", Model.of(false))))
                            .setConfirmLabel(Model.of("Apply"));
                    c.add(filters);
                }));
    }
}
