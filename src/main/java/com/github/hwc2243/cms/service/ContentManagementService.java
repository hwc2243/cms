package com.github.hwc2243.cms.service;

import com.github.hwc2243.cms.dto.PageComponentDTO;
import com.github.hwc2243.cms.dto.PageDTO;
import com.github.hwc2243.cms.model.PageComponentBlockType;
import com.github.hwc2243.cms.model.PageComponentContentState;
import com.github.hwc2243.cms.model.PageStatus;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ContentManagementService {

  private static final Pattern SLUG_PATTERN = Pattern.compile("^[a-z0-9]+(?:-[a-z0-9]+)*$");

  private final PageService pageService;
  private final PageComponentService blockService;
  private final CmsAssetService assetService;
  private final ContentRenderer contentRenderer;
  private final ContentComponentManagementService contentComponentService;
  private final TenantDiscriminator tenantDiscriminator;

  public ContentManagementService(
      PageService pageService,
      PageComponentService blockService,
      CmsAssetService assetService,
      ContentRenderer contentRenderer,
      ContentComponentManagementService contentComponentService,
      TenantDiscriminator tenantDiscriminator) {
    this.pageService = pageService;
    this.blockService = blockService;
    this.assetService = assetService;
    this.contentRenderer = contentRenderer;
    this.contentComponentService = contentComponentService;
    this.tenantDiscriminator = tenantDiscriminator;
  }

  @Transactional
  public PageDTO createDraft(ContentDraftRequest request, String actor)
      throws ServiceException {
    validateRequest(request);
    validateParent(null, request.parentPageId());
    if (pageService.fetchByParentPageIdAndSlug(request.parentPageId(), request.slug()) != null) {
      throw new ServiceException("A content page already exists for slug: " + request.slug());
    }

    validateAssets(request.components());
    LocalDateTime now = LocalDateTime.now();
    PageDTO page = pageFromRequest(request);
    setDraftMetadata(page, request);
    page.setParentPageId(request.parentPageId());
    page.setOrganizationId(tenantDiscriminator.getOrganizationId());
    page.setStatus(PageStatus.DRAFT);
    page.setVersion(1);
    page.setCreatedAt(now);
    page.setUpdatedAt(now);
    page.setCreatedBy(actor);
    page.setUpdatedBy(actor);
    PageDTO saved = pageService.create(page);
    replaceComponents(saved.getId(), request.components(), PageComponentContentState.DRAFT);
    return saved;
  }

  @Transactional
  public PageDTO updateDraft(Long pageId, ContentDraftRequest request, String actor)
      throws ServiceException {
    validateRequest(request);
    PageDTO page = requiredPage(pageId);
    validateParent(pageId, request.parentPageId());
    PageDTO slugOwner = pageService.fetchByParentPageIdAndSlug(
        request.parentPageId(), request.slug());
    if (slugOwner != null && !Objects.equals(slugOwner.getId(), pageId)) {
      throw new ServiceException("A content page already exists for slug: " + request.slug());
    }

    validateAssets(request.components());
    page.setSlug(request.slug());
    page.setParentPageId(request.parentPageId());
    page.setOrganizationId(tenantDiscriminator.getOrganizationId());
    setDraftMetadata(page, request);
    page.setUpdatedAt(LocalDateTime.now());
    page.setUpdatedBy(actor);
    PageDTO saved = pageService.update(page);
    deleteBlocks(pageId, PageComponentContentState.DRAFT);
    replaceComponents(pageId, request.components(), PageComponentContentState.DRAFT);
    return saved;
  }

  /** Saves the submitted editor state and publishes it in one transaction. */
  @Transactional(rollbackFor = Exception.class)
  @CacheEvict(cacheNames = "publishedContent", allEntries = true)
  public PageDTO saveAndPublish(Long pageId, ContentDraftRequest request, String actor)
      throws ServiceException {
    updateDraft(pageId, request, actor);
    return publishPage(pageId, actor);
  }

  @Transactional(rollbackFor = Exception.class)
  @CacheEvict(cacheNames = "publishedContent", allEntries = true)
  public PageDTO createAndPublish(ContentDraftRequest request, String actor) throws ServiceException {
    PageDTO page = createDraft(request, actor);
    return publishPage(page.getId(), actor);
  }

  @Transactional(readOnly = true)
  public RenderedPage previewPage(Long pageId) throws ServiceException {
    PageDTO page = requiredPage(pageId);
    List<PageComponentDTO> blocks = previewBlocks(pageId);
    return renderPage(draftMetadata(page), blocks);
  }

  @Cacheable(cacheNames = "publishedContent", key = "#slug")
  @Transactional(readOnly = true)
  public RenderedPage getPublishedPage(String slug) throws ServiceException {
    return getPublishedPageByPath(slug);
  }

  @Transactional(readOnly = true)
  public RenderedPage getPublishedPageByPath(String path) throws ServiceException {
    PageDTO page = resolvePublishedPage(path);
    if (page == null || page.getStatus() != PageStatus.PUBLISHED) {
      return null;
    }
    return renderPage(page, blocksFor(page.getId(), PageComponentContentState.PUBLISHED));
  }

  @Transactional(readOnly = true)
  public PublishedPageNavigation resolvePublishedNavigation(String path)
      throws ServiceException {
    PageDTO page = resolvePublishedPage(path);
    if (page == null || page.getStatus() != PageStatus.PUBLISHED) {
      return null;
    }

    List<PageDTO> breadcrumbs = new ArrayList<>();
    PageDTO cursor = page;
    while (cursor != null) {
      breadcrumbs.add(0, cursor);
      Long parentId = cursor.getParentPageId();
      cursor = parentId == null ? null : pageService.get(parentId);
    }

    return new PublishedPageNavigation(
        renderPage(page, blocksFor(page.getId(), PageComponentContentState.PUBLISHED)),
        breadcrumbs,
        pageService.findByParentPageIdAndStatus(page.getId(), PageStatus.PUBLISHED)
            .stream().sorted(PageOrder.DTO).toList());
  }

  @Transactional
  @CacheEvict(cacheNames = "publishedContent", allEntries = true)
  public PageDTO publishPage(Long pageId, String actor) throws ServiceException {
    PageDTO page = requiredPage(pageId);
    List<PageComponentDTO> drafts = blocksFor(pageId, PageComponentContentState.DRAFT);
    if (drafts.isEmpty() && !(Boolean.TRUE.equals(page.getDraftMetadata())
        && !blocksFor(pageId, PageComponentContentState.PUBLISHED).isEmpty())) {
      throw new ServiceException("Cannot publish a page without draft blocks: " + pageId);
    }

    if (!drafts.isEmpty()) {
      validateAssetsFromDtos(drafts);
      List<PageComponentDTO> publicationBlocks = previewBlocks(pageId);
      deleteBlocks(pageId, PageComponentContentState.PUBLISHED);
      for (PageComponentDTO block : publicationBlocks) {
        copyBlock(block, PageComponentContentState.PUBLISHED);
      }
      deleteBlocks(pageId, PageComponentContentState.DRAFT);
    }

    if (Boolean.TRUE.equals(page.getDraftMetadata())) {
      page.setTitle(page.getDraftTitle());
      page.setSummary(page.getDraftSummary());
      page.setSeoTitle(page.getDraftSeoTitle());
      page.setMetaDescription(page.getDraftMetaDescription());
      page.setDraftTitle(null);
      page.setDraftSummary(null);
      page.setDraftSeoTitle(null);
      page.setDraftMetaDescription(null);
      page.setDraftMetadata(false);
    }

    page.setStatus(PageStatus.PUBLISHED);
    page.setVersion(page.getVersion() == null ? 1 : page.getVersion() + 1);
    page.setPublishedAt(LocalDateTime.now());
    page.setUpdatedAt(LocalDateTime.now());
    page.setUpdatedBy(actor);
    return pageService.update(page);
  }

  @Transactional
  @CacheEvict(cacheNames = "publishedContent", allEntries = true)
  public PageDTO archivePage(Long pageId, String actor) throws ServiceException {
    PageDTO page = requiredPage(pageId);
    page.setStatus(PageStatus.ARCHIVED);
    page.setUpdatedAt(LocalDateTime.now());
    page.setUpdatedBy(actor);
    return pageService.update(page);
  }

  private PageDTO pageFromRequest(ContentDraftRequest request) {
    PageDTO page = new PageDTO();
    page.setSlug(request.slug());
    page.setTitle(request.title());
    page.setSummary(request.summary());
    return page;
  }

  private void setDraftMetadata(PageDTO page, ContentDraftRequest request) {
    page.setDraftTitle(request.title());
    page.setDraftSummary(request.summary());
    page.setDraftSeoTitle(request.seoTitle());
    page.setDraftMetaDescription(request.metaDescription());
    page.setDraftMetadata(true);
  }

  /** Applies editable values to a detached DTO for the editor and preview. */
  public PageDTO draftMetadata(PageDTO page) {
    if (Boolean.TRUE.equals(page.getDraftMetadata())) {
      page.setTitle(page.getDraftTitle());
      page.setSummary(page.getDraftSummary());
      page.setSeoTitle(page.getDraftSeoTitle());
      page.setMetaDescription(page.getDraftMetaDescription());
    }
    return page;
  }

  private PageDTO resolvePublishedPage(String path) throws ServiceException {
    if (path == null || path.isBlank()) {
      return null;
    }

    Long parentPageId = null;
    PageDTO page = null;
    for (String segment : path.split("/")) {
      if (segment.isBlank()) {
        continue;
      }
      page = pageService.fetchByParentPageIdAndSlug(parentPageId, segment);
      if (page == null || page.getStatus() != PageStatus.PUBLISHED) {
        return null;
      }
      parentPageId = page.getId();
    }
    return page;
  }

  private void validateParent(Long pageId, Long parentPageId) throws ServiceException {
    if (parentPageId == null) {
      return;
    }
    if (Objects.equals(pageId, parentPageId)) {
      throw new ServiceException("A page cannot be its own parent");
    }

    PageDTO parent = requiredPage(parentPageId);
    Set<Long> visited = new LinkedHashSet<>();
    PageDTO cursor = parent;
    while (cursor != null) {
      if (!visited.add(cursor.getId())) {
        throw new ServiceException("Page hierarchy contains a cycle");
      }
      if (Objects.equals(cursor.getId(), pageId)) {
        throw new ServiceException("A page cannot be moved below one of its descendants");
      }
      Long ancestorId = cursor.getParentPageId();
      cursor = ancestorId == null ? null : requiredPage(ancestorId);
    }
  }

  private void replaceComponents(Long pageId, List<PageComponentInput> inputs,
      PageComponentContentState state) throws ServiceException {
    List<PageComponentInput> blocks = inputs == null ? List.of() : inputs;
    for (int index = 0; index < blocks.size(); index++) {
      PageComponentInput input = blocks.get(index);
      PageComponentDTO block = new PageComponentDTO();
      block.setPageId(pageId);
      block.setOrganizationId(tenantDiscriminator.getOrganizationId());
      block.setSortOrder(input.sortOrder() == null ? index : input.sortOrder());
      block.setBlockType(input.blockType());
      block.setHeading(input.heading());
      block.setBody(input.body());
      block.setPrimaryAssetId(input.primaryAssetId());
      block.setSecondaryAssetIds(serializeIds(input.secondaryAssetIds()));
      block.setMetadataJson(input.metadataJson());
      block.setVisible(input.visible() == null || input.visible());
      block.setContentComponentId(input.contentComponentId());
      block.setContentState(state);
      blockService.create(block);
    }
  }

  private void copyBlock(PageComponentDTO source, PageComponentContentState state)
      throws ServiceException {
    PageComponentDTO block = new PageComponentDTO();
    block.setPageId(source.getPageId());
    block.setOrganizationId(tenantDiscriminator.getOrganizationId());
    block.setSortOrder(source.getSortOrder());
    block.setBlockType(source.getBlockType());
    block.setHeading(source.getHeading());
    block.setBody(source.getBody());
    block.setPrimaryAssetId(source.getPrimaryAssetId());
    block.setSecondaryAssetIds(source.getSecondaryAssetIds());
    block.setMetadataJson(source.getMetadataJson());
    block.setVisible(source.getVisible());
    block.setContentComponentId(source.getContentComponentId());
    block.setContentState(state);
    blockService.create(block);
  }

  private List<PageComponentDTO> blocksFor(Long pageId, PageComponentContentState state)
      throws ServiceException {
    return blockService.findAll().stream()
        .filter(block -> Objects.equals(block.getPageId(), pageId))
        .filter(block -> block.getContentState() == state)
        .sorted(Comparator.comparing(PageComponentDTO::getSortOrder,
            Comparator.nullsLast(Comparator.naturalOrder())))
        .toList();
  }

  private void deleteBlocks(Long pageId, PageComponentContentState state)
      throws ServiceException {
    for (PageComponentDTO block : blocksFor(pageId, state)) {
      blockService.delete(block.getId());
    }
  }

  private RenderedPage renderPage(PageDTO page, List<PageComponentDTO> blocks)
      throws ServiceException {
    Set<Long> ids = new LinkedHashSet<>();
    for (PageComponentDTO block : blocks) {
      if (block.getPrimaryAssetId() != null) {
        ids.add(block.getPrimaryAssetId());
      }
      ids.addAll(parseIds(block.getSecondaryAssetIds()));
    }
    Map<Long, ResolvedCmsAsset> assets = assetService.resolveAssets(ids);
    List<RenderedPageComponent> renderedBlocks = new ArrayList<>();
    List<PageComponentDTO> draftBlocks = blocksFor(page.getId(), PageComponentContentState.DRAFT);
    for (PageComponentDTO block : blocks) {
      RenderedContentComponent referenced = block.getContentComponentId() == null
          ? null : contentComponentService.getPublished(block.getContentComponentId());
      String html = referenced != null ? referenced.html()
          : block.getBlockType() == PageComponentBlockType.MARKDOWN
              ? contentRenderer.markdown(block.getBody())
              : contentRenderer.richText(block.getBody());
      List<ResolvedCmsAsset> secondary = parseIds(block.getSecondaryAssetIds()).stream()
          .map(assets::get)
          .filter(Objects::nonNull)
          .toList();
      PageComponentDTO draft = block.getContentState() == PageComponentContentState.PUBLISHED
          ? draftBlocks.stream()
              .filter(candidate -> Objects.equals(candidate.getSortOrder(), block.getSortOrder()))
              .findFirst()
              .orElse(null)
          : null;
      renderedBlocks.add(new RenderedPageComponent(
          block.getId(), block.getSortOrder(),
          referenced == null ? block.getBlockType() : com.github.hwc2243.cms.model.PageComponentBlockType.valueOf(referenced.blockType().name()),
          referenced == null ? block.getHeading() : referenced.heading(),
          referenced == null ? block.getBody() : html, html,
          referenced == null ? assets.get(block.getPrimaryAssetId()) : referenced.primaryAsset(),
          secondary, block.getMetadataJson(),
          block.getVisible(), draft == null ? null : draft.getId(), draft != null,
          block.getContentState() == PageComponentContentState.DRAFT));
    }
    return new RenderedPage(page.getId(), page.getSlug(), page.getTitle(), page.getSummary(),
        page.getStatus(), page.getVersion(), page.getPublishedAt(), renderedBlocks,
        page.getSeoTitle(), page.getMetaDescription());
  }

  private List<PageComponentDTO> previewBlocks(Long pageId) throws ServiceException {
    List<PageComponentDTO> published = blocksFor(pageId, PageComponentContentState.PUBLISHED);
    List<PageComponentDTO> drafts = blocksFor(pageId, PageComponentContentState.DRAFT);
    if (drafts.isEmpty()) {
      return published;
    }
    List<PageComponentDTO> merged = new ArrayList<>();
    Set<Integer> draftOrders = drafts.stream()
        .map(PageComponentDTO::getSortOrder)
        .collect(Collectors.toSet());
    for (PageComponentDTO block : published) {
      PageComponentDTO replacement = drafts.stream()
          .filter(candidate -> Objects.equals(candidate.getSortOrder(), block.getSortOrder()))
          .findFirst()
          .orElse(null);
      merged.add(replacement == null ? block : replacement);
    }
    merged.addAll(drafts.stream()
        .filter(block -> !draftOrders.contains(block.getSortOrder())
            || published.stream().noneMatch(publishedBlock -> Objects.equals(
                publishedBlock.getSortOrder(), block.getSortOrder())))
        .toList());
    return merged.stream()
        .sorted(Comparator.comparing(PageComponentDTO::getSortOrder,
            Comparator.nullsLast(Comparator.naturalOrder())))
        .toList();
  }

  private void validateRequest(ContentDraftRequest request) throws ServiceException {
    if (request == null || request.slug() == null || !SLUG_PATTERN.matcher(request.slug()).matches()) {
      throw new ServiceException("Slug must contain lowercase letters, numbers, and hyphens only");
    }
    if (request.title() == null || request.title().isBlank()) {
      throw new ServiceException("Title is required");
    }
    if (request.seoTitle() != null && request.seoTitle().length() > 255) {
      throw new ServiceException("SEO title must be at most 255 characters");
    }
    for (PageComponentInput block : request.components() == null ? List.<PageComponentInput>of() : request.components()) {
      if (block.blockType() == null) {
        throw new ServiceException("Block type is required");
      }
    }
  }

  private void validateAssets(List<PageComponentInput> blocks) throws ServiceException {
    Set<Long> ids = new LinkedHashSet<>();
    for (PageComponentInput block : blocks == null ? List.<PageComponentInput>of() : blocks) {
      if (block.primaryAssetId() != null) ids.add(block.primaryAssetId());
      ids.addAll(block.secondaryAssetIds() == null ? List.of() : block.secondaryAssetIds());
    }
    assetService.validateAssetIds(ids);
  }

  private void validateAssetsFromDtos(List<PageComponentDTO> blocks) throws ServiceException {
    Set<Long> ids = new LinkedHashSet<>();
    for (PageComponentDTO block : blocks) {
      if (block.getPrimaryAssetId() != null) ids.add(block.getPrimaryAssetId());
      ids.addAll(parseIds(block.getSecondaryAssetIds()));
    }
    assetService.validateAssetIds(ids);
  }

  private PageDTO requiredPage(Long pageId) throws ServiceException {
    PageDTO page = pageService.get(pageId);
    if (page == null) throw new ServiceException("Content page not found: " + pageId);
    return page;
  }

  private String serializeIds(List<Long> ids) {
    return ids == null ? null : ids.stream().map(String::valueOf).collect(Collectors.joining(","));
  }

  private List<Long> parseIds(String value) throws ServiceException {
    if (value == null || value.isBlank()) return List.of();
    try {
      return java.util.Arrays.stream(value.split(","))
          .map(String::trim).filter(id -> !id.isBlank()).map(Long::valueOf).toList();
    } catch (NumberFormatException ex) {
      throw new ServiceException("Invalid secondary document ID list: " + value, ex);
    }
  }
}
