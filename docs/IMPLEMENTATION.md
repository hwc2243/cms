# Implementation Plan

This plan implements the reusable `cms` Spring module described in the PRD and
technical design. The module must not depend on `usma` application classes.

## Phase 1: Module and ServiceBuilder setup

- Establish `cms` as a standalone Maven Spring module.
- Add the ServiceBuilder Maven plugin using the module's configured version.
- Create `cms/src/main/resources/service.xml`.
- Define `page` and `pageComponent` entities, including relationships,
  status, ordering, Markdown body, document IDs, and audit data.
- Confirm generated packages and host extension points.
- Generate `Page`/`PageComponent` DTOs and services from those names; do not
  introduce a compatibility layer for the pre-release names.
- Enable ServiceBuilder multitenancy with the `organizationId` discriminator
  and regenerate all CMS sources. Verify that generated finders and services
  enforce tenant scope.
- Mark each tenant-owned entity with `multitenant="true"`. The Maven plugin is
  configured with `replace=true` so existing derived sources are refreshed when
  `service.xml` changes; do not use ServiceBuilder's destructive `clean` option
  against this source tree because it also removes handwritten extensions.

Generated entities and services are the persistence API. Do not create parallel
hand-written JPA entities for the same data.

## Phase 2: Content model

Define `ContentStatus` (`DRAFT`, `PUBLISHED`, `ARCHIVED`), component types
(`MARKDOWN`, `RICH_TEXT`, `HERO`, `IMAGE_BANNER`, `DOCUMENT_LIST`, `CALLOUT`,
`CARD_GRID`, `VIDEO`), page metadata, SEO fields, audit fields, and ordered
components with visibility, body, versioned configuration, and `Long` Document
Library references. Add component-specific validation for configuration and
YouTube URLs.

The model must match the finders and services generated from `service.xml`.

## Phase 3: Document Library integration

Create a provider-neutral CMS asset service and a replaceable resolver. The
initial providers are Document Library files and YouTube videos. The Document
Library provider uses the generated service layer directly because both modules
run in the same Spring Boot application; it validates IDs, resolves filename,
MIME type, and public URL, and never copies binary content. The YouTube provider
validates and normalizes approved URLs and produces safe embed URLs.

Store editorial asset names, descriptions, status, and audit data in CMS
persistence. Components reference CMS asset IDs rather than provider-specific
IDs. Omit/log missing assets during public rendering.

Keep a remote/HTTP implementation as a possible future adapter, but do not make
REST part of the initial CMS-to-Document-Library contract.

Keep external response DTOs separate from the CMS content model.

Add an asset-picker query boundary for the admin UI. It should support search,
folder and MIME/type filtering, and thumbnail/download URLs without making the
editor depend on Document Library persistence details.

Implement fixed asset references first. Reserve a future many-to-many asset/tag
model and constrained dynamic asset-slot query; do not expose arbitrary tag or
database queries to templates. Dynamic asset changes must participate in cache
invalidation and preview diagnostics.

## Phase 4: Markdown rendering and sanitization

Create a `ContentRenderer` that converts Markdown to HTML with a
CommonMark-compatible renderer, sanitizes the result with an explicit allowlist,
and returns safe HTML for Thymeleaf rendering. Expose it through a Thymeleaf
dialect, attribute processor, or host-registered helper. Rich-text blocks use
the same sanitization boundary.

Create a CMS Thymeleaf asset processor for image output, safe download links,
optional PDF preview, and YouTube embeds. All modes accept a CMS asset ID and
resolve through the provider-neutral asset service.

## Phase 5: Content services and lifecycle

Implement a `ContentManagementService` on generated ServiceBuilder services.
It supports draft creation/update, preview, published lookup, publication,
archival, versioning, audit data, and cache eviction. Draft edits must not alter
published blocks. Publication validates and sanitizes before replacing the
published block set transactionally.

Add the admin page workflow around this service: list pages, edit metadata,
manage ordered components, select assets, preview, publish, and archive. Use
the same rendered view model for preview and public rendering.

## Phase 6: Web integration

Provide configurable public and authoring controllers or controller components.
The conventional public API is `GET /api/content/{slug}`. Admin prefixes,
security configuration, and view names are host-configurable. Admin routes
require `ROLE_ADMIN` or `ROLE_CONTENT_EDITOR`.

## Phase 7: Verification

Add tests for ServiceBuilder generation and host integration, draft isolation,
publication, Markdown rendering, XSS sanitization, Document Library validation,
missing-asset degradation, asset-tag output, YouTube URL validation, asset
metadata updates, cache invalidation, and configurable security and route
prefixes. Add a fixture that
reproduces the reference home page with HERO, CARD_GRID, and CALLOUT.

## Recommended first vertical slice

Build the smallest complete workflow before implementing tagging or a broad
visual builder:

1. Rename the pre-release schema to `page` and `pageComponent`, then add the
   CMS-managed `asset` model with `DOCUMENT` and `YOUTUBE_VIDEO` kinds.
2. Implement fixed asset references, Document Library resolution, YouTube URL
   validation, and the safe Thymeleaf `cms:asset` processor.
3. Implement the Page service contract for draft, preview, publish, archive,
   and ordered components.
4. Build a minimal authenticated admin editor for page metadata and four
   component types: `HERO`, `CARD_GRID`, `CALLOUT`, and `RICH_TEXT`.
5. Add the Document Library asset picker and YouTube asset form to that editor.
6. Recreate the reference home page from CMS data and verify that draft edits,
   preview, publication, missing assets, and stand-alone Thymeleaf asset usage
   all work.

Defer `assetTag`, dynamic asset slots, component nesting beyond the card grid,
layout editing, revision history, and page export until this vertical slice is
stable. Tagging should be added as a separate feature because it changes cache
invalidation and makes published output less deterministic.
