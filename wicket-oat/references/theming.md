# Wicket Oat Appearance: skins, themes and modes

Three choices, each made apart from the others; every combination works:

- **Skin** (`OatSkin`, `data-skin`): the shapes - corners, control heights, type sizes, borders, shadows, focus ring, label style.
- **Theme** (`OatTheme`, `data-theme`): the colours and the font, each colour with a light and a dark value.
- **Mode** (`OatMode`, `data-mode`): `LIGHT`, `DARK`, or `SYSTEM` (the default, follows the operating system, no script).

`OatAppLayout` (and `OatHtml` on your own base page) sets all three on `<html>` from the current user's choices and adds the skin's and the theme's stylesheets. There is no special session class: each choice is kept by an `OatPreferenceStore` - by default a `CookiePreferenceStore` (cookies `oat-skin`, `oat-theme`, `oat-mode`, kept for a year, cached in the session).

## Built-in skins
`OatSkin` constants: `OAT` (Oat UI's own look, the default; no stylesheet), and after shadcn/ui's styles `VEGA` (classic), `LYRA` (boxy and sharp, small type), `NOVA` (compact), `MAIA` (soft, pill buttons), `MIRA` (dense), `LUMA` (round and raised), `RHEA` (rounded and light), `SERA` (editorial: square, spaced capitals, underlined fields), `SKETCH` (hand-drawn, Balsamiq Sans font). `SIVA` (since 0.9.0) has thick outlines, hard shadows and yellow highlights; with `OatTheme.DEFAULT` it also brings its own colours (a blue sidebar) and the Bricolage Grotesque font, other themes keep theirs. `OatSkin` is a record (`value`, `label`, `stylesheet`); `OatSkin.builtIns()` lists them.

## Built-in themes
`OatTheme` constants: `DEFAULT` (Oat's own neutral colours, the default), `HARBOR` (navy and slate, rounder corners), `PAPER` (warm paper, serif font; suits `SERA`), `CONSOLE` (monospace, green accent, capital labels). `OatTheme` is a record (`value`, `label`, `icon`, `stylesheet`); `OatTheme.builtIns()` lists them. There are no `LIGHT`/`DARK` themes: light and dark is the mode.

## Configuring
`WicketOats.install(app)` returns the application's `OatSettings`:

```java
WicketOats.install(this)
        .setDefaultSkin(OatSkin.VEGA)          // OAT by default
        .setDefaultTheme(OatTheme.HARBOR)      // DEFAULT by default
        .setDefaultMode(OatMode.SYSTEM)        // SYSTEM by default
        .addTheme(new OatTheme("brand", "Brand", "🏷️", new CssResourceReference(App.class, "brand.css")))
        .setThemeStore(new SessionPreferenceStore("oat-theme"));   // optional: session only, no cookie
```

`setSkins(List.of(...))` and `setThemes(List.of(...))` limit what users can pick; `addSkin`/`addTheme` add your own; `setSkinStore`/`setThemeStore`/`setModeStore` take any `OatPreferenceStore` (`load()`/`save(String)`), e.g. one backed by a user profile. `OatSettings.get()` returns the settings during a request.

## Changing them
```java
OatSkin.setCurrent(OatSkin.SERA);     // for the current user; null goes back to the default
OatTheme.setCurrent(OatTheme.PAPER);
OatMode.setCurrent(OatMode.DARK);
OatTheme theme = OatTheme.current();  // the stored choice if registered, else the default (never null)
```

`new OatSkinSwitcher("id")`, `new OatThemeSwitcher("id")` and `new OatModeSwitcher("id")` render stateless links, one per choice (theme and mode show their icon, skins their name), marking the current one with `aria-current="true"`.

## Applying them
- `OatAppLayout` applies all three to `<html>` automatically.
- With your own base page: `add(new OatHtml("html"))` on `<html wicket:id="html">`. It sets `data-skin`, `data-theme`, `data-mode`, `data-density` and `lang`, adds the stylesheets, and is transparent, so the page's components can sit anywhere inside it.
- `Oat.Behaviors.theme(OatTheme.HARBOR)` pins one component to a theme, `Oat.Behaviors.mode(OatMode.LIGHT)` to a mode, whatever the user chose. Such a part starts from Oat's own values, so it takes nothing from the page's theme, and keeps the page's skin. A skin is for the whole page.

## Density
Independent of skin and theme: `OatSettings.setDensity(OatDensity.COMPACT)` tightens spacing and body text app-wide (`DEFAULT` otherwise). `OatAppLayout` sets it as `data-density` on `<html>`. `Oat.Behaviors.density(OatDensity.COMPACT)` makes one component compact, e.g. a large table; `Oat.Behaviors.density(OatDensity.DEFAULT)` keeps one part at Oat's own spacing in a compact app.

## Custom themes
Set Oat's colour variables for the theme's `data-theme` value, each as `light-dark(<light>, <dark>)` so it follows the mode, then register the theme:

```css
[data-theme="brand"] {
    --background: light-dark(#ffffff, #0b1d2e);
    --foreground: light-dark(#0b2a42, #d6e9f8);
    --card: light-dark(#ffffff, #10283f);
    --primary: light-dark(#0e7490, #2fb3c9);
    --primary-foreground: light-dark(#ffffff, #0b1d2e);
    --border: light-dark(#c4dbeb, #1c3d5c);
    --oat-radius: .75rem;                         /* optional: large corners; the others follow */
    --font-sans: "Inter", system-ui, sans-serif;  /* optional */
}
```

Register it with its stylesheet (`new OatTheme("brand", "Brand", "🏷️", new CssResourceReference(App.class, "brand.css"))`) so Oat adds it to the pages that use it, or without one (`new OatTheme("brand", "Brand")`) when the rules are in a stylesheet every page has. Printed pages are always light. For dark cards that aren't near-black, `--oat-status-tint: 15%;` keeps tinted badges and alerts at 4.5:1.

Skin and theme values must be lowercase letters, digits and dashes. Only registered skins and themes are accepted from the cookie; an unknown value (e.g. a 0.7.x theme such as `nord`) falls back to the default.
