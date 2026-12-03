# CMS

Reusable Spring Boot content management module with ServiceBuilder persistence,
server-side Markdown rendering, and in-process Document Library integration.

## Run the standalone example

The module includes a small H2-backed application that seeds and renders a
published page with both Markdown and rich-text blocks.

```bash
cd cms
mvn spring-boot:run
```

Open <http://localhost:8080/> to view the rendered page.

Move the mouse over the rendered content to reveal the pencil icon. Select it
to edit the block. Markdown blocks expose the Markdown source; rich-text blocks
use a Tiptap visual editor. **Save draft** stores the edit without changing the
published page; **Publish draft** makes it live.

`RICH_TEXT` blocks store sanitized HTML in `contentBlock.body`. The example
loads pinned Tiptap browser modules from `esm.sh`; applications embedding the
CMS should bundle those modules with their own frontend build. Rich text is
sanitized both before persistence and before server-side rendering.

The executable artifact is also produced as:

```text
target/cms-0.0.1-SNAPSHOT-exec.jar
```

The CMS build bundles the pinned Tiptap dependencies into the JAR. Maven
invokes npm during `generate-resources`, so a local build requires Node.js and
npm in `PATH`. The resulting editor bundle is served from
`/js/tiptap-rich-text.js`; it does not require browser access to a CDN.

## Use the module in a host application

Add the CMS dependency and import the generated configuration/components from
the `com.github.hwc2243.cms` package. The host application should provide its
own database, security, cache configuration, and public asset URL provider.

Create and publish content through `ContentManagementService`:

```java
ContentDraftRequest request = new ContentDraftRequest(
    "about",
    "About",
    "About this site",
    List.of(new ContentBlockInput(
        0,
        ContentBlockBlockType.MARKDOWN,
        null,
        "# About\n\nThis is Markdown content.",
        null,
        null,
        null,
        true)));

ContentPageDTO page = contentManagementService.createDraft(request, actor);
contentManagementService.publishPage(page.getId(), actor);
```

Published content can be rendered in a Thymeleaf template using the safe
renderer output:

```html
<section th:utext="${@contentRenderer.markdown(block.body)}"></section>
```

The CMS uses the in-process `DocumentFileService` by default. Hosts can provide
a `DocumentAssetUrlProvider` bean to control the public URL generated for a
Document Library file.
