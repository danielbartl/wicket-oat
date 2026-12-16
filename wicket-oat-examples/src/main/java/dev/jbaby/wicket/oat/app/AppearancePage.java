package dev.jbaby.wicket.oat.app;

import dev.jbaby.wicket.oat.Oat;
import dev.jbaby.wicket.oat.OatDensity;
import dev.jbaby.wicket.oat.OatMode;
import dev.jbaby.wicket.oat.OatSettings;
import dev.jbaby.wicket.oat.OatSkin;
import dev.jbaby.wicket.oat.OatTheme;
import dev.jbaby.wicket.oat.behaviors.ButtonBehavior;
import dev.jbaby.wicket.oat.components.OatModeSwitcher;
import dev.jbaby.wicket.oat.components.OatSkinSwitcher;
import dev.jbaby.wicket.oat.components.OatThemeSwitcher;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.link.Link;
import org.apache.wicket.util.io.IClusterable;

/** Skins, themes and modes, each chosen apart from the others, and the density. */
public class AppearancePage extends BasePage {

    public AppearancePage() {
        add(new Label("currentSkin", () -> label(OatSkin.current().label(), OatSkin.current().value())));
        add(new Label("currentTheme", () -> label(OatTheme.current().label(), OatTheme.current().value())));
        add(new Label("currentMode", () -> OatMode.current().value()));

        add(new OatSkinSwitcher("skins"));
        add(new OatThemeSwitcher("themes"));
        add(new OatModeSwitcher("modes"));

        // A few combinations at once, and back to the app's defaults
        add(appearanceLink("useSera", () -> {
            OatSkin.setCurrent(OatSkin.SERA);
            OatTheme.setCurrent(OatTheme.PAPER);
        }));
        add(appearanceLink("useLyra", () -> {
            OatSkin.setCurrent(OatSkin.LYRA);
            OatTheme.setCurrent(OatTheme.CONSOLE);
            OatMode.setCurrent(OatMode.DARK);
        }));
        // The custom theme registered in WicketOatApplication
        add(appearanceLink("useOcean", () -> OatTheme.setCurrent(OatSettings.get().findTheme("ocean"))));
        add(appearanceLink("useDefault", () -> {
            OatSkin.setCurrent(null);
            OatTheme.setCurrent(null);
            OatMode.setCurrent(null);
        }));

        // These cards keep their mode or theme whatever the page uses
        add(new WebMarkupContainer("lightCard").add(Oat.Behaviors.mode(OatMode.LIGHT)));
        add(new WebMarkupContainer("harborCard").add(Oat.Behaviors.theme(OatTheme.HARBOR)));

        // The same table at the default and at the compact density, each pinned
        WebMarkupContainer standard = new WebMarkupContainer("defaultTable");
        standard.add(Oat.Behaviors.density(OatDensity.DEFAULT));
        add(standard);
        WebMarkupContainer compact = new WebMarkupContainer("compactTable");
        compact.add(Oat.Behaviors.density(OatDensity.COMPACT));
        add(compact);
    }

    private static String label(String label, String value) {
        return label + " (" + value + ")";
    }

    private static Link<Void> appearanceLink(String id, Choice choice) {
        Link<Void> link = new Link<>(id) {
            @Override
            public void onClick() {
                choice.make();
            }
        };
        link.add(Oat.Behaviors.button().setStyle(ButtonBehavior.Style.OUTLINE));
        return link;
    }

    /** What a link chooses. */
    @FunctionalInterface
    private interface Choice extends IClusterable {
        void make();
    }
}
