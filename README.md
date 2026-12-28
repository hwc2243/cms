# CMS

The whole-page and individual-component editors share the same Body fragment,
toolbar, and editor lifecycle. Each page block has an independent Tiptap instance
when its type is `RICH_TEXT`, including newly added blocks. Reordering retains
the editor content, removing a block destroys its editor and handlers, and saving
submits each body's value in the displayed block order. Markdown conversion uses
the page controller's authorized `/convert` endpoint for page editing and the
component controller's endpoint for standalone editing.

Run `node src/test/frontend/editor-lifecycle.cjs` to check multi-editor isolation,
conversion cancellation, concurrent conversion, removal, and handler cleanup.

The component editor switches Body formats immediately when Type changes.
Selecting `RICH_TEXT` initializes Tiptap; selecting `MARKDOWN` destroys it and
restores the source textarea. Conversion preserves common headings, lists,
links, code, and image URLs. Returning to Markdown asks for confirmation because
colors, alignment, image placement, and CMS image metadata cannot be preserved.
Save draft persists the selected format. Conversion uses the controller's
authorized `/convert` POST endpoint and includes the host's CSRF token.

Rich-text editors include an Images toolbar. Register a Document Library image
as a published CMS asset with a working `DocumentAssetUrlProvider`, then choose
it with the image icon. Each inserted image has its own alternative text,
width, and left/right/own-line placement. Select an image to edit its settings
or remove it. Use **Start below images** to end text wrapping before subsequent
content. Multiple images are supported in the same component, and stack with
the text on narrow screens. Asset deletion checks embedded image references.

Hosts rendering component HTML themselves should load `/css/cms-content-media.css`
and wrap each body in `.cms-media-content` to contain floated images.
The `<cms:content>` tag includes these display styles automatically.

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

`RICH_TEXT` components store sanitized HTML in `pageComponent.body`. Tiptap is
bundled into the CMS JAR during the Maven build. Rich text is sanitized both
before persistence and before server-side rendering.

The executable artifact is also produced as:

```text
target/cms-0.0.1-SNAPSHOT-exec.jar
```

The CMS build bundles the pinned Tiptap dependencies into the JAR. Maven
invokes npm during `generate-resources`, so a local build requires Node.js and
npm in `PATH`. The resulting editor bundle is served from
`/js/tiptap-rich-text.js`; it does not require browser access to a CDN.

## Use the module in a host application

See [docs/USAGE.md](docs/USAGE.md) for dependency, configuration, persistence,
rendering, and host-controller examples. See [docs/SECURITY.md](docs/SECURITY.md)
for Spring Security configuration and authorization guidance.

Create and publish content through `ContentManagementService`:

```java
ContentDraftRequest request = new ContentDraftRequest(
    "about",
    "About",
    "About this site",
    List.of(new PageComponentInput(
        0,
        PageComponentBlockType.MARKDOWN,
        null,
        "# About\n\nThis is Markdown content.",
        null,
        null,
        null,
        true)));

PageDTO page = contentManagementService.createDraft(request, actor);
contentManagementService.publishPage(page.getId(), actor);
```

Published content can be rendered in a Thymeleaf template using the safe
renderer output:

```html
<section th:utext="${@contentRenderer.markdown(block.body)}"></section>
```

The CMS uses the in-process `DocumentFileService` by default. Hosts can provide
a `DocumentAssetUrlProvider` bean to control the public URL generated for a
Document Library file. Page components reference CMS asset IDs, which can point
to either a Document Library file or a validated YouTube asset.

For content that belongs inside a host-managed page, create and publish a
`ContentComponentDTO` through `ContentComponentManagementService`. Its
`componentKey` is tenant-scoped and can then be placed in any Thymeleaf
template with the CMS dialect:

```html
<cms:content key="site.home.intro" />
```

Only the published component for the current tenant is rendered. Markdown and
rich text are sanitized by CMS, and a published primary image or YouTube asset
is included when present. The generated `ContentComponentService` is also
available for tenant-filtered CRUD and listing operations.

Users authorized by `CmsAdminAuthorization` for `MANAGE_CONTENT_COMPONENTS`
see an Edit action when hovering over or focusing a `<cms:content>` block.
The link uses `cms.adminComponentsPath` (default `/admin/components`) and opens
the shared component editor; changes affect every use of that component.
Touch devices display the action without requiring hover. The tag includes
its own stylesheet, so host templates need no additional markup. Users denied
by the host policy receive the published content without editing controls.

The CMS ServiceBuilder schema is multitenant-aware through `organizationId`.
The standalone example uses the default discriminator, organization `0`.
Host applications should provide their own `TenantDiscriminator` bean.

The reusable admin controller is `AbstractContentComponentAdminController`.
Hosts expose it by extending it from a controller mapped to their desired admin
URL, just as they do for the page and asset admin controllers. The standalone
example exposes it at `/admin/components`.
