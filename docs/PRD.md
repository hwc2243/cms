# Product Requirements: Markdown Content Management

## Overview

`cms` is a reusable Spring module for editable website pages and content
blocks. It can be included by `usma` and other Spring Boot applications.

Content is stored as ServiceBuilder entities defined by
`cms/src/main/resources/service.xml`. Markdown is rendered server-side for
Thymeleaf views. Binary assets remain owned by the existing Document Library.

## Goals

- Provide reusable page and block content management.
- Support `DRAFT`, `PUBLISHED`, and `ARCHIVED` lifecycle states.
- Keep draft edits isolated from published content.
- Render sanitized Markdown server-side through Thymeleaf.
- Reuse the Document Library as the sole source of truth for files and images.
- Support configurable caching, security, and host integration.
- Let an authenticated admin design reusable pages from component types and
  save them as durable CMS content.
- Let editors select Document Library images/PDFs/downloads and reuse them in
  CMS pages and stand-alone Thymeleaf templates.
- Let editors manage external assets such as YouTube videos as database-backed
  CMS assets, without requiring a code release for metadata or URL changes.
- Scope pages, components, and CMS assets by organization through the
  ServiceBuilder tenant discriminator.

## Non-goals

- A separate binary storage system.
- Copying Document Library files into CMS storage.
- Multi-language or multi-stage approval workflows in v1.
- A general-purpose visual website builder or arbitrary custom HTML/CSS from
  editors.

## Users and permissions

| User | Role | Capabilities |
| --- | --- | --- |
| Site visitor | Anonymous/public | View published pages and referenced assets. |
| Content editor | `ROLE_CONTENT_EDITOR` | Create drafts, edit blocks, preview, publish, and archive. |
| Administrator | `ROLE_ADMIN` | All content editor capabilities. |

## Functional requirements

### Pages and blocks

Pages have a unique URL-safe slug, title, summary, status, version,
publication timestamp, and audit fields. Each page contains ordered blocks that
can be added, edited, reordered, hidden, or removed.

Initial component types are `MARKDOWN`, `RICH_TEXT`, `HERO`, `IMAGE_BANNER`,
`DOCUMENT_LIST`, `CALLOUT`, `CARD_GRID`, and `VIDEO`. Existing types should be
reused where possible; type-specific configuration must be validated rather
than treated as unrestricted JSON.

The reference home page should be reproducible as a site shell plus
`HERO -> CARD_GRID -> CALLOUT`. The CMS does not store the site's CSS.

The admin UI must provide page metadata and SEO fields, component insertion,
editing, reordering, hiding and removal, Document Library search/select,
validated YouTube URL entry, draft save, authenticated preview, publish, and
archive. It must call `ContentManagementService` rather than write generated
entities directly.

### Markdown rendering

Markdown blocks are rendered on the server before being passed to Thymeleaf.
The module should provide a renderer usable through a Thymeleaf helper,
attribute, or dialect processor, for example:

```html
<section th:utext="${@contentRenderer.markdown(block.body)}"></section>
```

The renderer must sanitize generated HTML with an allowlist. Raw unsanitized
author input must never be emitted with `th:utext`.

### Document Library references

Components may reference CMS asset IDs. A CMS asset may wrap a Document Library
file or a validated external asset such as a YouTube video. Document-backed
assets retain the Document Library's `Long` document ID; external assets store
provider-specific normalized data in CMS persistence.

The CMS must not copy or own binary files. Invalid references fail during
authoring or publishing. A reference deleted after publication must degrade
gracefully during public rendering rather than causing a 500 response.

The CMS should expose a reusable Thymeleaf asset tag/dialect for image,
download, PDF-preview, and YouTube output. All modes resolve a CMS asset ID;
the asset provider determines how it is safely rendered.

Tag-based dynamic asset selection is a planned enhancement. It must be
explicitly opt-in, constrained by a typed query, previewable by editors, and
cache-aware so that adding a tagged asset does not silently produce surprising
public content.

### Lifecycle

- Saving a draft must not change the published page.
- Editors can preview drafts using the public rendering model.
- Publishing validates the draft, increments the version, records `publishedAt`,
  and invalidates public cache entries.
- Archiving removes the page from public resolution and invalidates its cache.

### Host integration

The module must not depend on `usma` classes. Host applications configure
security, database settings, URL prefixes, cache providers, and view names.

## Acceptance criteria

- A host can include the CMS module and generate its entities from the CMS
  ServiceBuilder definition.
- An unpublished draft is not publicly resolvable.
- A published page renders Markdown as sanitized server-side HTML.
- Editing a draft does not alter the current public page.
- Valid Document Library IDs resolve through the external API adapter.
- Invalid IDs fail validation during draft save or publication.
- Deleted published assets do not break public rendering.
- Unauthenticated users cannot access authoring endpoints.
