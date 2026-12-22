package com.github.hwc2243.cms.service;

import com.github.hwc2243.cms.dto.ContentComponentDTO;
import com.github.hwc2243.cms.model.ContentComponentStatus;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Tenant-aware lifecycle and rendering operations for standalone content
 * components. The generated ContentComponentService remains available for
 * ordinary CRUD and this service owns CMS-specific rules.
 */
@Service
public class ContentComponentManagementService {

  private static final Pattern KEY_PATTERN = Pattern.compile(
      "^[a-z0-9]+(?:[._-][a-z0-9]+)*$");

  private final ContentComponentService componentService;
  private final CmsAssetService assetService;
  private final ContentRenderer contentRenderer;
  private final TenantDiscriminator tenantDiscriminator;

  public ContentComponentManagementService(
      ContentComponentService componentService,
      CmsAssetService assetService,
      ContentRenderer contentRenderer,
      TenantDiscriminator tenantDiscriminator) {
    this.componentService = componentService;
    this.assetService = assetService;
    this.contentRenderer = contentRenderer;
    this.tenantDiscriminator = tenantDiscriminator;
  }

  @Transactional(readOnly = true)
  public RenderedContentComponent getPublished(String key) throws ServiceException {
    if (key == null || !KEY_PATTERN.matcher(key).matches()) {
      return null;
    }
    ContentComponentDTO component = componentService.fetchByComponentKey(key);
    return renderPublished(component);
  }

  @Transactional(readOnly = true)
  public RenderedContentComponent getPublished(Long id) throws ServiceException {
    return renderPublished(componentService.get(id));
  }

  private RenderedContentComponent renderPublished(ContentComponentDTO component)
      throws ServiceException {
    if (component == null || component.getStatus() != ContentComponentStatus.PUBLISHED) {
      return null;
    }
    String html = component.getBlockType() == null
        || component.getBlockType().name().equals("MARKDOWN")
        ? contentRenderer.markdown(component.getBody())
        : contentRenderer.richText(component.getBody());
    return new RenderedContentComponent(
        component.getId(), component.getComponentKey(), component.getTitle(), component.getBlockType(),
        component.getHeading(), html, assetService.resolve(component.getPrimaryAssetId()),
        component.getMetadataJson());
  }

  @Transactional
  public ContentComponentDTO createDraft(ContentComponentDTO component, String actor)
      throws ServiceException {
    validate(component);
    LocalDateTime now = LocalDateTime.now();
    component.setOrganizationId(tenantDiscriminator.getOrganizationId());
    component.setStatus(ContentComponentStatus.DRAFT);
    component.setVersion(1);
    component.setCreatedAt(now);
    component.setUpdatedAt(now);
    component.setCreatedBy(actor);
    component.setUpdatedBy(actor);
    assetService.validateAssetIds(component.getPrimaryAssetId() == null
        ? java.util.List.of() : java.util.List.of(component.getPrimaryAssetId()));
    return componentService.create(component);
  }

  @Transactional
  public ContentComponentDTO updateDraft(ContentComponentDTO component, String actor)
      throws ServiceException {
    validate(component);
    ContentComponentDTO existing = componentService.get(component.getId());
    if (existing == null) {
      throw new ServiceException("Content component not found: " + component.getId());
    }
    component.setOrganizationId(tenantDiscriminator.getOrganizationId());
    component.setStatus(ContentComponentStatus.DRAFT);
    component.setVersion(existing.getVersion() == null ? 1 : existing.getVersion());
    component.setCreatedAt(existing.getCreatedAt());
    component.setCreatedBy(existing.getCreatedBy());
    component.setUpdatedAt(LocalDateTime.now());
    component.setUpdatedBy(actor);
    return componentService.update(component);
  }

  @Transactional
  public ContentComponentDTO publish(Long id, String actor) throws ServiceException {
    ContentComponentDTO component = componentService.get(id);
    if (component == null) {
      throw new ServiceException("Content component not found: " + id);
    }
    if (component.getBody() == null || component.getBody().isBlank()) {
      throw new ServiceException("Cannot publish a content component without body: " + id);
    }
    component.setOrganizationId(tenantDiscriminator.getOrganizationId());
    component.setStatus(ContentComponentStatus.PUBLISHED);
    component.setVersion(component.getVersion() == null ? 1 : component.getVersion() + 1);
    component.setPublishedAt(LocalDateTime.now());
    component.setUpdatedAt(LocalDateTime.now());
    component.setUpdatedBy(actor);
    return componentService.update(component);
  }

  private void validate(ContentComponentDTO component) throws ServiceException {
    if (component == null || component.getComponentKey() == null
        || !KEY_PATTERN.matcher(component.getComponentKey()).matches()) {
      throw new ServiceException("Content component key must contain lowercase letters, numbers, dots, hyphens, or underscores");
    }
    if (component.getBlockType() == null) {
      throw new ServiceException("Content component block type is required");
    }
    ContentComponentDTO existing = componentService.fetchByComponentKey(component.getComponentKey());
    if (existing != null && !Objects.equals(existing.getId(), component.getId())) {
      throw new ServiceException("A content component already exists for key: " + component.getComponentKey());
    }
  }
}
