# Contributing to Wicket Oat

## Building and testing

```bash
./mvnw test
```

This builds both `wicket-oat-core` (the library) and `wicket-oat-examples`
(the demo app) and runs their test suites.

## The showcase and the browser checks

The examples app's `/showcase` page shows every component as the website's component
showcase does, rendered by the library: `/showcase?skin=lyra&theme=console&mode=dark` in one skin, theme and mode,
`?density=compact` compact, `?scenario=button,badge` only those. Its scenarios are in
`Scenarios` (in `wicket-oat-examples`): markup with `wicket:id`s and the components that
fill it.

Two kinds of test use it:

- `ShowcasePreviewsTest`, part of `./mvnw test`, renders every scenario and writes their
  markup to `wicket-oat-examples/target/showcase/previews.json`. With
  `-Dshowcase.site=../wicket-oat-site/index.html` (a checkout of the `gh-pages` branch) it
  also puts each preview into the website's card with the same `data-preview` attribute;
  without it, that spec is skipped.
- `ShowcaseBrowserTest` opens the page in Chromium with Playwright. It fails on any
  WCAG 2.2 AA violation axe-core finds, with every built-in skin and every built-in theme
  in light and dark mode, on any console error (such as a style or script the Content
  Security Policy blocked), and on a control that shows no focus when tabbed to, in light
  and dark mode, with forced colors and in every skin. It runs in CI, or with

  ```bash
  ./mvnw install -DskipTests -pl wicket-oat-core -am
  ./mvnw test -pl wicket-oat-examples -Pbrowser
  ```

  Playwright downloads its Chromium the first time; set `BROWSER_EXECUTABLE` to use
  another one.

A new component gets a scenario, so the checks cover it.

## Writing tests

The tests are the library's executable specification: someone reading them should learn
what a component does without opening its code. Each test class specifies one component,
behavior or page (`OatDialogTest`, `ContextMenuBehaviorTest`, `InvoicePageTest`), and each
test one thing it does, in the given/when/then form:

```java
@Test
void givenAFieldOnAPage_whenSubmittedEmptyOverAjax_thenTheFieldIsSentBackInError() {
    // given
    tester.startPage(FieldTestPage.class);
    tester.newFormTester("form").setValue("name:input", "");

    // when
    tester.executeAjaxEvent("form:submit", "click");

    // then
    assertThat(tester.getLastResponseAsString()).contains("data-field=\"error\"").contains("&#039;Full name&#039; is required.");
}
```

- The name is `givenX_whenY_thenZ`, in plain words about the situation, the action and
  the outcome.
- The body has a `// given`, a `// when` and a `// then` block, in that order, separated by
  one blank line, with no blank lines inside a block. A given with nothing to set up
  explains why: `// given: a new invoice has no number yet`.
- One action per test: a second "when" is a second test, whose given brings it to that
  point.
- Assert outcomes, not how they come about: what the page or the Ajax response renders
  (with `TagTester`, `getTagByWicketId` or the response's text), what reaches the
  application (a model's new value, a callback's argument, a cookie), and what a script
  is told to do (`ot.toast("Saved.", ...)`). Avoid `assertLabel`, `assertVisible`/
  `assertInvisible`, `assertRenderedPage`, `assertComponentOnAjaxResponse`,
  `assertErrorMessages` and reading components or their behaviors: a component that is
  visible but renders nothing, or a label whose model is right but is escaped wrongly,
  passes those.
- Act as the browser does. `Browser` (in each module's tests) clicks, ticks and types by
  what the page rendered, and posts a context menu's choice to the URL the row renders;
  don't call a behavior directly.
- Exceptions are caught with `catchThrowable` in the when block and asserted in the then
  block.
- Shared setup that every test needs, such as the tester, goes into a `@BeforeEach`
  named after what it sets up (`aTesterForTheExampleApp()`); everything a test relies on
  stays visible in its given block.

## Running the examples app

See the "Running the Examples" section of the [README](README.md#running-the-examples).

## Pull requests

- Keep PRs focused on a single change.
- Include tests for new or changed behavior, written as described in
  [Writing tests](#writing-tests).
- Make sure `./mvnw test` passes before opening a PR.
- Texts a component renders itself are resources in a `.properties` file next to
  it, with a `_<lang>.utf8.properties` translation for each supported language
  (`de`, `es`, `fr`, `it`, `ja`, `nl`, `pt`). `TranslationsTest` fails if a key
  or a file is missing, so add a translation with every new text.

## Releasing

Releases go to Maven Central (namespace `dev.jbaby`) from the `Release`
workflow, which runs when a `v*` tag is pushed or when you start it by hand. It needs these repository
secrets:

- `MAVEN_CENTRAL_USERNAME` / `MAVEN_CENTRAL_PASSWORD`: a user token generated
  on [central.sonatype.com](https://central.sonatype.com/account)
- `MAVEN_GPG_KEY`: the ASCII-armored private signing key
  (`gpg --armor --export-secret-keys <key-id>`), whose public key is on a
  keyserver such as `keys.openpgp.org`
- `MAVEN_GPG_PASSPHRASE`: that key's passphrase

To release:

1. Set the release version (`./mvnw versions:set -DnewVersion=X.Y.Z -DgenerateBackupPoms=false`),
   update the version in the README, the examples' Getting Started page
   (`GettingStartedPage.html`) and `CHANGELOG.md`, and commit.
2. Push the commit to `master`, then click **Run workflow** on the
   [Release workflow's page](https://github.com/danielbartl/wicket-oat/actions/workflows/release.yml).
   It uploads `wicket-oat-parent` and `wicket-oat-core` in the version `master` has,
   tags that commit and creates the GitHub release. Or tag and push yourself:
   `git tag -a vX.Y.Z -m "Wicket Oat X.Y.Z" && git push origin vX.Y.Z`. The workflow then
   checks that the tag matches the project version and does the rest.
3. The deployment waits on [central.sonatype.com](https://central.sonatype.com/publishing/deployments)
   until you click **Publish**.
4. Set the next development version (e.g. `X.Y+1.0-SNAPSHOT`) and commit.
