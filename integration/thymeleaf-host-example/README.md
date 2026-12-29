# CMS Thymeleaf host integration

This guide integrates the CMS into an existing Spring Boot and Thymeleaf
application. The host application owns the routes, security, site layout,
navigation, CSS, and templates. The CMS supplies the content services,
rendering workflow, and reusable controller base classes.

## 1. Add the CMS dependency

Install or publish the CMS artifact, then add it to the host application's
`pom.xml`:

```xml
<dependency>
  <groupId>com.github.hwc2243</groupId>
  <artifactId>cms</artifactId>
  <version>0.0.2</version>
</dependency>
```

The CMS depends on the Document Library service layer. If the host uses CMS
document assets, make sure the matching Document Library artifact is available
in the host's Maven repository.

## 2. Import the CMS configuration

Import `CmsConfiguration` from the host application's main configuration:

```java
@SpringBootApplication
@Import(CmsConfiguration.class)
public class WebsiteApplication {
  public static void main(String[] args) {
    SpringApplication.run(WebsiteApplication.class, args);
  }
}
```

`CmsConfiguration` registers the CMS services, generated repositories, entity
scan, content renderer, and Document Library service bridge. It does not
register the example controllers or admin routes.

If the host uses the in-process Document Library, import both configurations:

```java
@Import({CmsConfiguration.class, DocumentLibraryConfiguration.class})
```

The host still supplies its own datasource, database migration strategy, and
Spring Security configuration.

## 3. Configure tenancy and authorization

For a single-tenant host, no tenant bean is required; CMS supplies a default
discriminator whose organization ID is `0`.

For a multitenant host, provide a `TenantDiscriminator` bean. Its
`getOrganizationId()` value is applied to CMS pages, page components, and
assets:

```java
@Bean
TenantDiscriminator tenantDiscriminator(CurrentOrganization organization) {
  return organization::getId;
}
```

Provide a `CmsAdminAuthorization` bean for production admin access. The
permissive fallback is intended for the standalone example only:

```java
@Bean
CmsAdminAuthorization cmsAdminAuthorization(CurrentUser currentUser) {
  return (action, resourceId) -> {
    if (!currentUser.hasRole("CONTENT_ADMIN")) {
      throw new CmsAdminAccessDeniedException(action, resourceId);
    }
  };
}
```

## 4. Add a public content controller

Create a concrete controller in the host application. The CMS base controller
provides `/`, `/{slug}`, page lookup, publication filtering, and the model;
the host chooses the route:

```java
@Controller
@RequestMapping("/content")
public class ContentController extends CmsContentController {
  public ContentController(
      PageService pageService,
      ContentManagementService contentManagementService,
      CmsNavigationService navigationService) {
    super(pageService, contentManagementService, navigationService);
  }
}
```

The controller supplies these model attributes to `cms/page.html`:

| Attribute | Purpose |
| --- | --- |
| `pages` | Published pages available for navigation |
| `currentPage` | The selected `RenderedPage` with safe component HTML |

The host can use a different route by changing `@RequestMapping`.

## 5. Add the admin controllers

Create host-owned concrete controllers for the CMS admin workflows. The host
chooses the URL prefixes and provides the authenticated actor identity.

```java
@Controller
@RequestMapping("/admin/pages")
public class PageAdminController extends AbstractPageAdminController {
  public PageAdminController(
      PageService pageService,
      PageComponentService componentService,
      ContentManagementService contentManagementService,
      AssetService assetService,
      CmsAdminAuthorization authorization,
      ContentFormatConverter formatConverter,
      PageOrderingService orderingService) {
    super(pageService, componentService, contentManagementService,
        assetService, authorization, formatConverter, orderingService);
  }

  @Override
  public String getCurrentActor() {
    return currentUserId();
  }
}
```

For the asset administration workflow, extend
`AbstractAssetAdminController` and inject `AssetService`, `CmsAssetService`,
the Document Library services, and `CmsAdminAuthorization`:

```java
@Controller
@RequestMapping("/admin/assets")
public class AssetAdminController extends AbstractAssetAdminController {
  // Delegate the required services to the superclass constructor and return
  // the authenticated actor from getCurrentActor().
}
```

The host owns authorization, actor identity, route prefixes, CSRF handling, and
access to the admin routes.

## 6. Apply the host's Thymeleaf theme

Host templates take precedence over templates packaged in the CMS JAR. Copy or
create host-owned versions of the public and admin templates as needed:

```text
src/main/resources/templates/cms/page.html
src/main/resources/templates/cms/empty.html
src/main/resources/templates/admin/pages.html
src/main/resources/templates/admin/page-edit.html
src/main/resources/templates/admin/page-preview.html
src/main/resources/templates/admin/assets.html
```

Every CMS admin page includes these shared fragments:

```text
src/main/resources/templates/cms/fragments/layout.html
```

Override that file in the host application to provide the site's header,
navbar, shared CSS, and theme assets:

```html
<th:block th:fragment="adminHead">
  <link rel="stylesheet" th:href="@{/css/site.css}">
</th:block>

<header th:fragment="adminHeader" class="site-header">
  <a th:href="@{/}">Site name</a>
  <nav>
    <a th:href="${adminUrls.pages}">Pages</a>
    <a th:href="${adminUrls.assets}">Assets</a>
    <a th:href="${adminUrls.siteHome}">View site</a>
  </nav>
</header>
```

The admin model includes `adminUrls`, which contains the host-selected pages,
assets, and site-home paths. This keeps the shared navigation independent of
hard-coded CMS route prefixes.

## 7. Secure the routes

Protect the concrete routes in the host security configuration. At minimum,
the public content route can be anonymous while admin routes require the
host's content-management role:

```java
http.authorizeHttpRequests(auth -> auth
    .requestMatchers("/content/**").permitAll()
    .requestMatchers("/admin/pages/**", "/admin/assets/**")
        .hasRole("CONTENT_ADMIN")
    .anyRequest().authenticated());
```

Keep CSRF protection enabled for admin POST requests. The packaged admin
templates include a conditional `_csrf` hidden field; host-overridden forms
must preserve the equivalent CSRF token.

## 8. Create and publish content

Use `ContentManagementService` rather than writing directly to generated
entities:

```java
ContentDraftRequest request = new ContentDraftRequest(
    "about",
    "About",
    "About this site",
    List.of(new PageComponentInput(
        0,
        PageComponentBlockType.MARKDOWN,
        "About",
        "# About\n\nThis is Markdown content.",
        null,
        null,
        null,
        true)));

PageDTO page = contentManagementService.createDraft(request, actor);
contentManagementService.publishPage(page.getId(), actor);
```

`RenderedPage` components expose safe `html` output for Thymeleaf:

```html
<article th:each="component : ${page.components}"
         th:if="${component.visible}">
  <h2 th:if="${component.heading}" th:text="${component.heading}"></h2>
  <div th:utext="${component.html}"></div>
</article>
```

## Component text storage

CMS 0.0.22 uses ServiceBuilder's `text` type for `body`, `metadataJson`, and
`secondaryAssetIds` in both `pageComponent` and `contentComponent`. They remain
Java `String` values throughout the DTOs, services, and controllers; the generated
entities now use `@Column(columnDefinition = "text")`. New databases therefore
support content longer than 255 characters. The Maven plugin explicitly uses
ServiceBuilder core 0.21.4, which adds this type.

Existing PostgreSQL databases also need their columns widened. Apply this schema
migration before accepting content edits (USMA supplies upgrade `1.0.9`):

```sql
ALTER TABLE page_component
    ALTER COLUMN body TYPE text,
    ALTER COLUMN metadata_json TYPE text,
    ALTER COLUMN secondary_asset_ids TYPE text;

ALTER TABLE content_component
    ALTER COLUMN body TYPE text,
    ALTER COLUMN metadata_json TYPE text,
    ALTER COLUMN secondary_asset_ids TYPE text;
```

Existing values are preserved. Titles, headings, keys, and other short strings
retain their existing mappings. Keep the `text` declarations in `service.xml`;
editing generated entity annotations directly would be overwritten on a build.

## Rich-text tables

The shared Tiptap editor includes table controls for inserting a table, adding
and deleting rows or columns, toggling the header row, and deleting the table.
Table markup is stored as part of the component body. The CMS sanitizer keeps
table structure and safe cell span/width attributes; public pages load the
content stylesheet for readable table borders and headers. Hosts using the CMS
public content templates should include `/css/cms-content-media.css`.

## Page SEO metadata

The page editor provides an optional SEO title and meta description. The public
title falls back to the visible page title when the SEO title is blank; no
description tag is emitted when the description is blank. The title, summary,
SEO title and description are saved as a draft and become public with the
content when the page is published. The editor's Publish button saves and
publishes the currently submitted page in one transaction. Preview shows draft
metadata and is marked `noindex, nofollow`.

Host templates that override `cms/page` should use `currentPage.seoTitle` and
`currentPage.metaDescription` in their HTML head with escaped Thymeleaf output.
The existing `currentPage.title` remains the visible and navigation title.
Slug and parent changes retain their existing immediate behavior.

Existing databases need the nullable columns added before the new CMS starts.
With Spring Boot's default naming strategy, PostgreSQL hosts can apply:

```sql
ALTER TABLE page ADD COLUMN IF NOT EXISTS seo_title varchar(255);
ALTER TABLE page ADD COLUMN IF NOT EXISTS meta_description text;
ALTER TABLE page ADD COLUMN IF NOT EXISTS draft_title varchar(255);
ALTER TABLE page ADD COLUMN IF NOT EXISTS draft_summary varchar(255);
ALTER TABLE page ADD COLUMN IF NOT EXISTS draft_seo_title varchar(255);
ALTER TABLE page ADD COLUMN IF NOT EXISTS draft_meta_description text;
ALTER TABLE page ADD COLUMN IF NOT EXISTS draft_metadata boolean;
```

Existing title and summary values continue as published values; no backfill is
required. USMA supplies upgrade 1.0.10, and its schema updater adds the columns
before the application starts using them.

## Navigation ordering

The Pages screen links to **Order navigation** at `${cms.adminPagesPath}/order`
(default `/admin/pages/order`). This themed CMS screen groups root pages and each
parent's children separately. Up/down buttons save immediately; only siblings
are reordered. Draft and archived pages are included so their positions are
retained when published. The public navbar continues to show only published
pages with published ancestors.

`Page.sortOrder` controls position within a sibling group. Navigation sorts by
position, then case-insensitive title and ID for ties; unassigned positions sort
last. New pages append to their sibling group, changing a page's parent appends
it to the new group, and ordinary edits retain its saved position. These rules
apply through the primary `PageService` bean (`OrderedPageServiceImpl`), including
programmatic creates and edits. Use `PageOrderingService.move(id, "up" / "down",
actor)` to reorder; assigning `sortOrder` through ordinary DTO updates does not
override the saved position. Reordering changes navigation metadata immediately
without publishing drafts or changing page URLs or content.

The page admin controller constructor now requires `PageOrderingService`, as in
the example above. Hosts must authorize `CmsAdminAction.REORDER_PAGES` for the
ordering screen and move requests. The routes and links use the configured admin
page prefix. The screen uses the same `adminHead` and `adminHeader` layout hooks
as the other CMS admin screens; its tables intentionally retain saved order
rather than using the sortable list hook.

For an existing database, add the nullable integer column for `Page.sortOrder`
(`sort_order` with Spring Boot's default physical naming strategy) before serving
requests, or allow the configured schema updater to add it. Afterward, invoke
`PageOrderingService.backfillCurrentTenant()` once in **each tenant context**.
This assigns previously unassigned positions in ID order within each sibling
group and preserves assigned positions on subsequent runs. USMA supplies upgrade
`1.0.8` to run this for its default tenant after its schema update. Hosts with
multiple tenants should run the same operation for every organization.

## Root-page navigation hooks

CMS renders root-page navigation through
`templates/cms/fragments/root-navigation.html`. Hosts can supply their own file
at that path with these fragments:

- `navigationLabel`: visible label; CMS defaults to `Content`. An empty
  `<th:block th:fragment="navigationLabel"></th:block>` removes it.
- `rootNavigation`: the complete navigation markup. Override it to control
  layout, Bootstrap classes, responsive collapse, and link appearance. Include
  `navigationLabel` with `th:replace` where the visible label belongs.
- `navigationHead`: CSS/style links included by the page's head.
- `navigationItem(item, nested)`: recursive item markup, used by the default
  CMS and USMA fragments. Each item has `id`, `title`, `path`, and `children`.

The model supplies `pages` (published root DTOs), `navigationPages` (the published
navigation tree), and `currentPath` (the selected relative CMS path). Hosts that
render a CMS navbar outside the CMS controller should populate `navigationPages`
using `CmsNavigationService.publishedTree()`. The tree excludes draft/archived
pages and descendants of unpublished parents, and contains full paths for links.
Render nothing when `navigationPages` is null or empty. USMA uses its
Bootstrap navigation, an empty label, and includes the same fragment from its
shared module layout so it appears once on both Home and CMS pages. Hosts must
provide the fragments called by their templates when overriding the file.
The parent title remains a normal link; an adjacent disclosure toggle opens its
subpages. Both templates use `/css/cms-navigation.css` and `/js/cms-navigation.js`
for nested menus, outside-click dismissal, and Escape-key handling. Hosts can
override the markup and theme the shared classes or the
`--cms-navigation-menu-bg` and `--cms-navigation-menu-color` CSS properties.

The default theme is a dark horizontal bar with bold white links, blue
active/hover text, and chevrons beside parents. To theme it in the client CSS:

```css
[data-cms-navigation] {
  --cms-navigation-bg: #18232f;
  --cms-navigation-color: #fff;
  --cms-navigation-active-color: #20a5ef;
  --cms-navigation-active-bg: transparent;
  --cms-navigation-font-family: system-ui, sans-serif;
  --cms-navigation-font-size: 1rem;
  --cms-navigation-font-weight: 700;
  --cms-navigation-gap: 1.4rem;
  --cms-navigation-padding: .8rem 1.25rem;
  --cms-navigation-radius: .25rem;
  --cms-navigation-menu-bg: #fff;
  --cms-navigation-menu-color: #202124;
  --cms-navigation-menu-hover-bg: #eef5fa;
  --cms-navigation-menu-border: #ddd;
}
```

The same variables work on a particular navbar such as `.cms-root-navbar`.
For more extensive changes, override `navigationHead` (include the shared
stylesheet before the client stylesheet) and/or `rootNavigation` and
`navigationItem`. USMA uses the shared theme and its own empty label.

Dropdowns open on mouse hover and close on leaving the item/submenu by default.
Parent titles remain links; arrows still toggle on click, touch, or keyboard.
For click-only dropdowns configure:

```yaml
cms:
  navigation:
    dropdown-trigger: click
```

Supported values are `hover` (default) and `click`. A custom fragment can also
set `data-dropdown-trigger="click"` on a particular navbar to override the
setting for that instance. Hover requires a fine mouse pointer; touch devices
always retain disclosure-button behavior. Outside clicks, Escape, and focus
leaving the navbar dismiss menus in either mode. A client requiring different
interaction can replace the script include in its `rootNavigation` fragment.

## Optional component-list enhancements

Pages, Assets, and Content Components use the same `.cms-admin-list` content
wrapper and `/css/cms-admin-list.css` styles. Hosts can control all three list
widths through their theme; for example:

```css
.cms-admin-list {
  --cms-admin-list-max-width: none;
}
```

CMS defaults to a centered `76rem` content area. These styles are loaded by
each list template, independently of the host's `adminHead` fragment.

To add a host-specific table library, provide
`templates/cms/fragments/component-list.html` in the host application with
the following fragments:

- `listHead`: table styles or other head assets.
- `listScripts`: scripts loaded after the component tables.

CMS provides empty defaults. The stable table IDs are
`cms-content-components-table` and `cms-inline-components-table`.
Each table is omitted when its list is empty, so initialization should check
whether the element exists. The last column contains editing actions.
The host can supply DataTables without replacing the CMS component-list template.

The Assets list follows the same pattern: override
`templates/cms/fragments/asset-list.html`, supplying `listHead` and `listScripts`.
Its table ID is `cms-assets-table`; the last column contains actions. The table
is omitted when there are no assets. USMA supplies Bootstrap DataTables through
these hooks, while CMS retains plain tables by default.

The Pages list also provides `listHead` and `listScripts` through
`templates/cms/fragments/page-list.html`. Its table ID is `cms-pages-table`,
and its last column contains actions. USMA initializes this table with search,
pagination, and ascending Title ordering; CMS's default hooks remain empty.

Asset administration includes an Add asset dropdown with separate YouTube and
Document Library forms, and per-asset edit and delete actions. The existing
`AbstractAssetAdminController` exposes these routes under the host's configured
asset path. Deletion removes CMS metadata only and refuses known page/content
component references; manually authored URLs and template references must be
maintained by the host.

## 9. Verify the integration

Confirm that:

1. The application starts with the host datasource and CMS configuration.
2. The public route renders a published page.
3. The admin page and asset routes require the host's authorization policy.
4. The host header/navbar appears on every CMS admin page.
5. Admin POST requests include valid CSRF tokens.
6. A multitenant host reads and writes content under the active organization.
