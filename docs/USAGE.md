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
        new ContentBlockInput(
            0,
            ContentBlockBlockType.MARKDOWN,
            "About",
            "# About\n\nThis is Markdown content.",
            null,
            null,
            null,
            true),
        new ContentBlockInput(
            1,
            ContentBlockBlockType.RICH_TEXT,
            "Details",
            "<p><strong>Rich text</strong> content.</p>",
            null,
            null,
            null,
            true)));

ContentPageDTO page = contentManagementService.createDraft(request, actor);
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

The `RenderedContentPage` contains blocks with safe `html` output:

```html
<article th:each="block : ${page.blocks}" th:if="${block.visible}">
  <h2 th:if="${block.heading}" th:text="${block.heading}"></h2>
  <div th:utext="${block.html}"></div>
</article>
```

If a host renders DTOs directly, use the CMS renderer bean and never emit raw
author input through `th:utext`:

```html
<div th:utext="${@contentRenderer.markdown(block.body)}"></div>
```

## Tiptap assets

The Maven build installs the pinned npm dependencies and bundles Tiptap into
the CMS JAR. The bundle is available at `/js/tiptap-rich-text.js` when the host
uses Spring Boot's default classpath static-resource handling. A host with a
custom static-resource policy must allow that path, or provide its own editor
page and asset mapping.

The CMS module does not require a JavaScript framework in the host application.

## Document Library references

CMS blocks store Document Library IDs, not binary data. Configure a
`DocumentAssetUrlProvider` when the host needs custom public asset URLs. The
CMS calls the Document Library service layer directly when both modules run in
the same application.
