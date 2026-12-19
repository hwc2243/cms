# Technical Design: Reusable Markdown CMS

## Module boundary

`cms` is a reusable Spring module that can be included in multiple Spring Boot
applications. It owns content persistence, lifecycle behavior, Markdown
rendering, sanitization, and integration abstractions. The host owns security,
database configuration, URL composition, and deployment.

The module must not import `usma` classes or assume a host package.

## Multitenancy

ServiceBuilder is configured with `multitenant="true"` and an
`organizationId` `long` tenant discriminator. Page, page-component, and asset
records are tenant-scoped, and generated finders/services enforce the current
discriminator.

The host application supplies the `TenantDiscriminator` bean. The standalone
demo uses `DefaultTenantDiscriminator`, which always returns organization ID
`0L`. A host with real organizations should replace that bean with an
authenticated request or session-backed implementation; it must never trust a
tenant ID supplied by an editor form.

## ServiceBuilder model

CMS persistence is defined in:

```text
cms/src/main/resources/service.xml
```

The initial entities are `page`, `pageComponent`, and `asset`.

`page` contains a unique slug, title, summary, lifecycle status,
publication version and timestamp, and creation/update audit fields.

`pageComponent` contains its related page, order, component type, heading, body,
document references, metadata, and visibility. Document references use the
Document Library's `Long` IDs.

`asset` contains CMS-owned editorial metadata and either a Document Library
reference or an external provider reference. The initial asset types are
`DOCUMENT` and `YOUTUBE_VIDEO`.

The ServiceBuilder definition is the persistence source of truth. Generated
files must not be hand-edited.

## Draft and publication representation

Draft and published content are represented by ServiceBuilder entities. Draft
blocks must be isolated from published blocks so an editor can save changes
without affecting visitors.

Publication validates and sanitizes the draft, replaces the published block set
transactionally, increments the page version, and clears the public cache. If
the generated model needs an explicit block-state field or separate draft
relation to express this distinction, that should be added to `service.xml`
rather than serializing the complete draft as an opaque snapshot.

## CMS asset bridge

The CMS stores provider-neutral asset IDs on page components. The CMS asset
service owns editorial metadata and delegates `DOCUMENT` assets to the
Document Library service layer. It delegates `YOUTUBE_VIDEO` assets to a
validated external-URL provider.

Its conceptual API is:

```java
void validateAssetIds(Collection<Long> ids);
Map<Long, ResolvedCmsAsset> resolveAssets(Collection<Long> ids);
```

`ResolvedCmsAsset` contains the CMS asset ID, kind, editorial name and
description, content type, and safe render/embed URLs. The host application
remains responsible for deciding how a Document Library file is served
publicly and for constructing its URL.

The resolver should remain an interface so a future remote adapter can be added,
but REST is not required for the initial integration.

Invalid references fail draft validation or publication. A reference deleted
after publication is logged and omitted from public output.

## Markdown and Thymeleaf rendering

The rendering pipeline is:

```text
Markdown source -> CommonMark renderer -> HTML allowlist sanitizer
              -> Thymeleaf model/view -> server-rendered response
```

The CMS exposes a `ContentRenderer` Spring bean for Thymeleaf expressions. The
renderer performs sanitization internally so callers do not need a separate
safety step:

```html
<section th:utext="${@contentRenderer.markdown(block.body)}"></section>
```

Rich-text blocks use the same sanitizer. URLs, links, images, and allowed HTML
elements must be restricted by the sanitizer policy.

## Services and lifecycle operations

The CMS service layer provides draft creation and update, page listing and
inspection, preview, published lookup by slug, publication, and archival.
Public lookup returns only `PUBLISHED` pages.

## Web and host integration

The module provides configurable controller components for public content,
authoring operations, and Thymeleaf page rendering. The conventional public
endpoint is `GET /api/content/{slug}`; admin prefixes are host-configurable.

Admin operations require `ROLE_ADMIN` or `ROLE_CONTENT_EDITOR`.

## Caching and resilience

Published-page reads may be cached by slug. Publication and archival evict the
affected slug immediately. Cache enablement and provider choice remain host
responsibilities.

Missing pages and archived pages resolve as not found. Missing published assets
must not cause a public 500 response.

## Page builder design proposal

Because the CMS is still in design, rename the generated entities now to
`page` and `pageComponent`. Use `Page` and `PageComponent` in the Java API and
admin UI. This avoids carrying the implementation-oriented
the old `ContentPage`/`ContentBlock` names into the first public contract and avoids a
later database/API migration.

A Page consists of page metadata plus an ordered list of reusable components.
Metadata should include the slug, title, summary, SEO title/description,
social image, template/theme key, navigation visibility/order, lifecycle, and
audit fields. Components should have a stable ID, type, editor label, order,
visibility, versioned configuration, body where applicable, and Document
Library references.

The reference home page maps cleanly to reusable components:

| Component | Reference use |
| --- | --- |
| `HERO` | Headline, copy, two actions, and featured-product card |
| `CARD_GRID` | Four Engineering Toolkit cards; cards remain nested data |
| `CALLOUT` | Full-width consulting CTA strip |
| `RICH_TEXT` / `MARKDOWN` | Editorial and technical content |
| `IMAGE_BANNER` | Image-led section with caption and link |
| `DOCUMENT_LIST` | PDFs and downloadable resources |
| `VIDEO` | Validated YouTube link/embed |

The current component types can be reused. Add `CARD_GRID` and `VIDEO`, and
make `metadataJson` a versioned, type-specific configuration rather than a
free-form escape hatch. The host application owns the site shell and CSS; the
CMS stores content and returns a rendered component view model.

The Page is stored as structured CMS data. The Document Library remains the
source of truth for binary files and images. If a page must be “stored in the
document library” for backup or download, generate an optional JSON/HTML
snapshot there; do not make the snapshot the editable source of truth.

### Admin authoring

The host should provide an authenticated `/admin/pages` area using
`ContentManagementService`. It needs page metadata, component insertion and
reordering, component-specific forms, draft save, authenticated preview,
publish, archive, and an asset picker backed by Document Library search.
Editors should select files by filename/thumbnail/type, while the page stores
only the document ID and editorial display fields.

### CMS assets, YouTube, and Thymeleaf

`cms:asset` should represent a CMS-managed asset, not only a Document Library
file. Use a provider-neutral CMS asset ID and a provider-specific payload:

| Asset kind | Source | Stored data |
| --- | --- | --- |
| `DOCUMENT` | Document Library | document ID plus editorial alt text, title, and description |
| `YOUTUBE_VIDEO` | YouTube | normalized video ID, original URL, title, description, thumbnail policy |

The CMS asset record should also have a name/label, description, status,
created/updated audit fields, and eventually tags. Document Library remains the
source of truth for the binary file; CMS owns the editorial asset record and
the external YouTube metadata. This lets an editor change a video title,
description, or URL without a code release.

The resolver returns a safe, provider-neutral view containing asset ID, kind,
label, description, MIME/type information where applicable, and a safe render
URL. It must never expose filesystem paths. Missing or unpublished assets
degrade to an accessible fallback instead of breaking the page.

YouTube URLs are validated when the CMS asset is created or updated. Accept
only approved YouTube hostnames, normalize the video ID, and render an
allowlisted privacy-enhanced embed URL. Never accept arbitrary iframe URLs from
authors. A `VIDEO` component references a CMS asset ID, just like an image or
PDF component; it does not store the URL directly.

The CMS provides a reusable Thymeleaf dialect/processor for both dynamic CMS pages
and hand-written host templates:

```html
<cms:asset id="${imageId}" as="image" alt="Product screenshot" />
<cms:asset id="${pdfId}" as="download" label="Architecture PDF" />
```

The processor chooses safe output based on asset kind and requested mode,
supporting image, download/link, PDF preview, and YouTube embed modes. A
fragment or helper fallback can support hosts that do not register the dialect,
but the dialect is the preferred reusable interface.

### Future tagging and dynamic asset lookup

Use fixed asset references first: a component stores a CMS asset ID and its
published output is deterministic. Add tagging later through a many-to-many
`assetTag` relation, with normalized tag keys such as `product/rallymaster`
and `role/hero-image`.

When tagging is introduced, support an explicit dynamic asset slot rather than
allowing arbitrary template queries. A slot can contain a constrained query:

```json
{
  "matchAll": ["product/rallymaster", "kind/image"],
  "limit": 1,
  "sort": "priority"
}
```

The editor should preview the resolved result and the component should define
what happens when there are zero or multiple matches. Dynamic lookup should be
opt-in because it can change a published page without a page edit. Asset/tag
changes must therefore invalidate affected page caches, and the system should
record the resolved asset IDs in preview/publish diagnostics. For high-value
pages, offer a “pin resolved asset” action that converts a dynamic selection
to a fixed reference.
