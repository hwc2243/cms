# Securing CMS authoring

The CMS owns content and lifecycle services, but the host application owns
authentication, authorization, and the authoring controllers. Do not rely on
hiding edit buttons in a template; every draft, preview, publish, archive, and
delete operation must be authorized on the server.

## Roles

The recommended roles are:

- `ROLE_CONTENT_EDITOR`: create and edit drafts, preview content, and publish
  when the application permits editors to publish.
- `ROLE_ADMIN`: all CMS operations.
- Anonymous users: published content only.

Applications may use different role names, but should keep the permissions
separate from the public content routes.

## Request authorization

A host application can protect its authoring URL prefix with a security filter
chain:

```java
@Bean
SecurityFilterChain applicationSecurity(HttpSecurity http) throws Exception {
  http.authorizeHttpRequests(auth -> auth
      .requestMatchers("/admin/cms/**").hasAnyRole("CONTENT_EDITOR", "ADMIN")
      .requestMatchers("/content/**").permitAll()
      .anyRequest().authenticated());
  return http.build();
}
```

`hasAnyRole("CONTENT_EDITOR", "ADMIN")` checks for the authorities
`ROLE_CONTENT_EDITOR` and `ROLE_ADMIN`.

If publishing requires a stronger permission than editing, use a separate
route or authority:

```java
@PostMapping("/admin/cms/pages/{pageId}/publish")
@PreAuthorize("hasAnyRole('CONTENT_PUBLISHER', 'ADMIN')")
public String publish(@PathVariable Long pageId, Authentication authentication)
    throws ServiceException {
  contentManagementService.publishPage(pageId, authentication.getName());
  return "redirect:/admin/cms";
}
```

Enable method security in the host application:

```java
@Configuration
@EnableMethodSecurity
class MethodSecurityConfiguration {
}
```

## Recommended controller boundary

Keep authoring endpoints in the host application or in a separately imported
admin controller. A typical controller should:

1. Require the appropriate Spring Security authority.
2. Load the target page or block through the CMS service layer.
3. Verify the user is allowed to edit that page or site.
4. Call `createDraft`, `updateDraft`, `previewPage`, `publishPage`, or
   `archivePage`.
5. Redirect or return a view without exposing unsanitized content.

The standalone example controllers, including the demonstration
`/admin/pages` controller, demonstrate the workflow but are not an
authorization model for production. They should not be copied into an
application without adding method or route security.

## Reusable admin controller authorization

The reusable `AbstractPageAdminController` and
`AbstractAssetAdminController` accept a host-provided `CmsAdminAuthorization`
policy. The CMS configuration supplies a permissive default for the standalone
demo; it does not depend on Spring Security.

Production applications should replace that bean with an implementation that
maps the CMS actions to the application's own authorities, roles, or policy
engine:

```java
@Bean
CmsAdminAuthorization cmsAdminAuthorization(MyPolicy policy) {
  return (action, resourceId) -> {
    if (!policy.allows(action, resourceId)) {
      throw new CmsAdminAccessDeniedException(action, resourceId);
    }
  };
}
```

The policy receives actions such as `CREATE_DRAFT`, `EDIT_DRAFT`, `PREVIEW`,
`PUBLISH`, `ARCHIVE`, and `MANAGE_ASSETS`. It can use the authenticated actor,
tenant context, site ownership, page ID, and any project-specific roles. Route
protection and CSRF remain responsibilities of the host application's security
configuration; the policy provides operation- and resource-level checks.

## CSRF and browser actions

Keep CSRF protection enabled for browser-based POST requests. Include the
CSRF token in forms submitted by the authoring UI. Do not disable CSRF merely
because the editor uses JavaScript.

For a Thymeleaf form, the host can include its configured CSRF fields, for
example:

```html
<input type="hidden"
       th:name="${_csrf.parameterName}"
       th:value="${_csrf.token}">
```

## Caching and authorization

Published-page caching must not be used to serve draft or preview responses.
Keep preview routes separate from public cached routes, and evict the affected
published slug after publication, archival, or draft changes that affect the
public view.

If content is tenant- or site-specific, enforce that scope before calling the
CMS service. A role check alone does not prevent an authorized editor from
accessing another site's content.

The CMS service definition is tenant-aware through `organizationId`. The demo
uses organization `0L`; production hosts must provide a discriminator derived
from authenticated tenant context and must not allow admin requests to select
an arbitrary organization ID.
