# Future Work

This document records follow-up improvements for making the CMS administration
controllers reusable by host applications.

## Reusable page administration controller

`AbstractPageAdminController` is a useful foundation for projects that want the
standard CMS page workflow while supplying their own controller mapping, actor
identity, security policy, and presentation. The current demo implementation
should be extended in the following areas.

### URL and view customization — implemented

The concrete controller can currently change its `@RequestMapping`, but the
base controller and Thymeleaf templates still contain hardcoded paths such as
`/admin/pages`, `/admin/assets`, and `/`. Redirects and links must be made
consistent with the concrete project's route configuration.

The CMS now uses an immutable `CmsAdminUrls` model object. Both abstract admin
controllers add it to their Thymeleaf model, and templates use it for links,
forms, and redirects. Host applications can override the page, asset, and site
paths through the abstract controller hooks.

The design alternatives considered were:

#### Configurable URL/view hooks

The base controller exposes protected methods such as:

```java
protected String pagesPath();
protected String assetsPath();
protected String siteHomePath();
protected String pageListView();
protected String pageEditView();
protected String pagePreviewView();
```

The default implementation would return the demo values, while a host project
could override only the values it needs to change.

Advantages:

- Simple for a small customization surface.
- Defaults stay close to the controller behavior.
- Redirects can be generated in one place.
- Easy for a host project to override one route or view.

Disadvantages:

- The number of override methods can grow quickly.
- URL relationships can become inconsistent if individual hooks are overridden
  independently.
- Templates still need a way to receive the configured values.
- Inheritance couples host applications to the base controller's method names.

#### URL model object

The controller builds an immutable URL model and places it in every admin view:

```java
public record CmsAdminUrls(
    String pages,
    String newPage,
    String assets,
    String siteHome) {
}
```

Templates would use values such as `${adminUrls.pages}` rather than embedding
absolute admin paths. A host application could provide or customize the URL
model through a URL builder or configuration object.

Advantages:

- All related URLs are visible as one coherent contract.
- Templates become independent of the demo route prefix.
- URL generation can handle path variables and context prefixes centrally.
- Easier to test than many protected override methods.
- Works well if the CMS later supports multiple admin UI modules or tenant-
  specific route prefixes.

Disadvantages:

- Requires a little more plumbing in every controller method and view model.
- The URL model can become large if it includes every possible action.
- A host project must understand the URL model contract rather than overriding
  one familiar method.
- View names and URL paths are different concerns and may need separate model
  objects.

Recommendation: use a small `CmsAdminUrls` model for links and redirects, and
keep only a few protected hooks for behavior that genuinely varies, such as
actor lookup, authorization, and lifecycle callbacks. Do not use a separate
hook for every individual URL unless the route structure truly differs.

### Actor resolution

Rename `getCurrentUsername()` to a more general actor concept, such as
`getCurrentActor()`, because audit fields may contain a user ID, service account,
email, or another stable principal identifier.

The default host integration should obtain the actor from Spring Security's
authenticated principal through an injectable `ContentActorProvider`. The demo
may continue to use a fixed actor, but production applications must not trust an
actor supplied by a form or URL.

### Authorization extension points — implemented

The abstract page and asset admin controllers now accept a host-provided
`CmsAdminAuthorization` policy. The standalone configuration supplies a
permissive implementation without requiring Spring Security. A production host
should replace it with a policy backed by its own authentication and
authorization system.

The policy receives explicit actions, including:

- `canViewPages()`
- `canEditPage(pageId)`
- `canPublishPage(pageId)`
- `canArchivePage(pageId)`

The host application's security configuration remains authoritative. The CMS
policy handles CMS-specific operation and resource checks; it does not replace
route protection, CSRF, or the host's authentication system.

### Lifecycle customization

Add optional hooks around page operations:

- before and after draft creation;
- before and after draft update;
- before and after publication;
- before and after archival.

Hooks should receive the page ID or DTO and actor, and should not allow a host
customization to bypass tenant checks or publication validation.

### Form and component handling

The current controller parses parallel request-parameter lists for component
fields. Replace this with a dedicated form model and component form mapper so
that validation errors can preserve the submitted form and identify the exact
component field that failed.

The page editor should eventually provide component-specific forms instead of
exposing the same heading/body/primary-asset fields for every component type.

### Asset administration controller

Create an `AbstractAssetAdminController` using the same URL, view, actor, and
authorization configuration model as the page controller. It should support
Document Library browsing, CMS asset metadata, YouTube asset editing, and
tenant-aware asset selection.

### Testing

Add controller tests proving that:

- a concrete controller can use a custom URL prefix;
- redirects and Thymeleaf links use the configured URLs;
- the current actor is used for audit fields;
- unauthorized edit, publish, and archive operations are rejected;
- validation errors return useful editor feedback;
- tenant isolation is preserved through admin operations.

