# CMS usage in a Spring Boot application

The CMS is a reusable Spring module. The standalone `CmsApplication` and its
example controllers are demonstration code; a consuming application should
provide its own controllers and views.

## Dependency and configuration

Install the CMS artifact in the host application's Maven repository, then add:

```xml
<dependency>
  <groupId>com.github.hwc2243</groupId>
  <artifactId>cms</artifactId>
  <version>0.0.1-SNAPSHOT</version>
</dependency>
```

Import the CMS configuration from the host application:

```java
@SpringBootApplication
@Import(CmsConfiguration.class)
public class WebsiteApplication {
  public static void main(String[] args) {
    SpringApplication.run(WebsiteApplication.class, args);
  }
}
```

The host application supplies its own datasource and JPA settings. If it also
uses the in-process Document Library, import its configuration as well:

```java
@Import({CmsConfiguration.class, DocumentLibraryConfiguration.class})
```

The CMS configuration registers generated CMS services, persistence, the
renderer, and the Document Library service-layer bridge. It does not register
the standalone example controllers.

## Creating and publishing content

Use `ContentManagementService` rather than writing directly to the generated
entities for lifecycle operations:

```java
ContentDraftRequest request = new ContentDraftRequest(
    "about",
    "About",
    "About this site",
    List.of(
        new PageComponentInput(
            0,
            PageComponentBlockType.MARKDOWN,
            "About",
            "# About\n\nThis is Markdown content.",
            null,
            null,
            null,
            true),
        new PageComponentInput(
            1,
            PageComponentBlockType.RICH_TEXT,
            "Details",
            "<p><strong>Rich text</strong> content.</p>",
            null,
            null,
            null,
            true)));

PageDTO page = contentManagementService.createDraft(request, actor);
contentManagementService.publishPage(page.getId(), actor);
```

`MARKDOWN` content is stored as Markdown. `RICH_TEXT` content is stored as
sanitized HTML. Do not bypass `ContentManagementService` when accepting
author input; it preserves draft isolation and publication behavior.

## Rendering content

For a server-rendered Thymeleaf view, use the rendered page returned by the
management service:

```java
@GetMapping("/about")
public String about(Model model) throws ServiceException {
  model.addAttribute("page", contentManagementService.getPublishedPage("about"));
  return "about";
}
```

The `RenderedPage` contains page components with safe `html` output:

```html
<article th:each="component : ${page.components}" th:if="${component.visible}">
  <h2 th:if="${component.heading}" th:text="${component.heading}"></h2>
  <div th:utext="${component.html}"></div>
</article>
```

If a host renders DTOs directly, use the CMS renderer bean and never emit raw
author input through `th:utext`:

```html
<div th:utext="${@contentRenderer.markdown(component.source)}"></div>
```

## Tiptap assets

The Maven build installs the pinned npm dependencies and bundles Tiptap into
the CMS JAR. The bundle is available at `/js/tiptap-rich-text.js` when the host
uses Spring Boot's default classpath static-resource handling. A host with a
custom static-resource policy must allow that path, or provide its own editor
page and asset mapping.

The CMS module does not require a JavaScript framework in the host application.

## Document Library references

Page components store CMS asset IDs, not provider-specific IDs. Configure a
`DocumentAssetUrlProvider` when the host needs custom public Document Library
URLs. The CMS calls the Document Library service layer directly when both
modules run in the same application.

## Page components and Thymeleaf assets

Use the generated `PageDTO`/`PageComponentDTO` as the editorial Page API. Build
admin forms around component types rather than exposing
`metadataJson` as a free-form editor. A reference home page can be composed as:

```text
HERO -> CARD_GRID -> CALLOUT
```

with `RICH_TEXT`, `IMAGE_BANNER`, `DOCUMENT_LIST`, and `VIDEO` available for
other pages. The host supplies the site shell and CSS; the CMS supplies the
ordered, sanitized component view model.

The CMS Thymeleaf dialect provides a reusable CMS asset boundary for
Document Library files and external assets such as YouTube videos:

```html
<cms:asset id="${imageId}" as="image" alt="RallyMaster screenshot" />
<cms:asset id="${pdfId}" as="download" label="Download the guide" />
<cms:asset id="${videoId}" as="youtube" title="RallyMaster overview" />
```

The asset ID refers to a CMS asset record, not necessarily a Document Library
ID. The record resolves through the appropriate provider and emits only the
safe element appropriate to the requested mode. A stand-alone Thymeleaf page
can use the same asset service without creating a CMS Page.

The demonstration admin asset library is available at `/admin/assets`. It can
create validated YouTube assets and wrap files selected from the Document
Library as CMS assets. Page editing uses the resulting CMS asset list rather
than requiring editors to enter provider-specific IDs. Production hosts should
secure the route and can replace the example picker with a richer library UI.

The first implementation should use fixed asset IDs. Future tag-based lookup
should be represented by an explicit, constrained asset slot and previewed by
the editor; templates should never execute arbitrary asset searches.
