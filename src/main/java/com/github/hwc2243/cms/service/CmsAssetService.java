package com.github.hwc2243.cms.service;

import com.github.hwc2243.cms.dto.AssetDTO;
import com.github.hwc2243.cms.model.AssetAssetType;
import com.github.hwc2243.cms.model.AssetStatus;
import com.github.hwc2243.documentlibrary.dto.DocumentFileDTO;
import com.github.hwc2243.documentlibrary.service.DocumentFileService;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Owns CMS asset metadata and resolves provider-specific render data safely. */
@Service
public class CmsAssetService {

  private static final Pattern YOUTUBE_ID = Pattern.compile("^[A-Za-z0-9_-]{11}$");
  private static final List<String> YOUTUBE_HOSTS = List.of(
      "youtube.com", "www.youtube.com", "m.youtube.com", "youtu.be");

  private final AssetService assetService;
  private final DocumentFileService documentFileService;
  private final DocumentAssetUrlProvider documentUrlProvider;
  private final TenantDiscriminator tenantDiscriminator;
  private final PageComponentService pageComponents;
  private final ContentComponentService contentComponents;

  public CmsAssetService(
      AssetService assetService,
      DocumentFileService documentFileService,
      ObjectProvider<DocumentAssetUrlProvider> documentUrlProvider,
      TenantDiscriminator tenantDiscriminator,
      PageComponentService pageComponents,
      ContentComponentService contentComponents) {
    this.assetService = assetService;
    this.documentFileService = documentFileService;
    this.documentUrlProvider = documentUrlProvider.getIfAvailable(() -> document -> null);
    this.tenantDiscriminator = tenantDiscriminator;
    this.pageComponents = pageComponents;
    this.contentComponents = contentComponents;
  }

  @Transactional
  public AssetDTO createYoutubeAsset(String name, String description, String url, String actor)
      throws ServiceException {
    String videoId = youtubeVideoId(url);
    if (name == null || name.isBlank()) {
      throw new ServiceException("Asset name is required");
    }
    AssetDTO asset = new AssetDTO();
    asset.setName(name.trim());
    asset.setOrganizationId(tenantDiscriminator.getOrganizationId());
    asset.setDescription(description);
    asset.setAssetType(AssetAssetType.YOUTUBE_VIDEO);
    asset.setStatus(AssetStatus.PUBLISHED);
    asset.setExternalUrl(url);
    asset.setExternalId(videoId);
    asset.setCreatedAt(java.time.LocalDateTime.now());
    asset.setUpdatedAt(java.time.LocalDateTime.now());
    asset.setCreatedBy(actor);
    asset.setUpdatedBy(actor);
    return assetService.create(asset);
  }

  @Transactional
  public AssetDTO createDocumentAsset(
      String name, String description, Long documentId, String actor) throws ServiceException {
    DocumentFileDTO document = documentFile(documentId);
    if (document == null) {
      throw new ServiceException("Document file not found: " + documentId);
    }
    AssetDTO asset = new AssetDTO();
    asset.setName(name == null || name.isBlank() ? document.getName() : name.trim());
    asset.setOrganizationId(tenantDiscriminator.getOrganizationId());
    asset.setDescription(description);
    asset.setAssetType(AssetAssetType.DOCUMENT);
    asset.setStatus(AssetStatus.PUBLISHED);
    asset.setDocumentId(documentId);
    asset.setCreatedAt(java.time.LocalDateTime.now());
    asset.setUpdatedAt(java.time.LocalDateTime.now());
    asset.setCreatedBy(actor);
    asset.setUpdatedBy(actor);
    return assetService.create(asset);
  }

  @Transactional(rollbackFor = Exception.class)
  public AssetDTO updateAsset(Long id, String name, String description, String url,
      Long documentId, String actor) throws ServiceException {
    AssetDTO asset = requiredAsset(id);
    if (asset.getAssetType() == AssetAssetType.YOUTUBE_VIDEO) {
      String videoId = youtubeVideoId(url);
      if (name == null || name.isBlank()) throw new ServiceException("Asset name is required");
      asset.setName(name.trim());
      asset.setExternalUrl(url.trim());
      asset.setExternalId(videoId);
    } else if (asset.getAssetType() == AssetAssetType.DOCUMENT) {
      DocumentFileDTO document = documentFile(documentId);
      if (document == null) throw new ServiceException("Document file not found: " + documentId);
      asset.setDocumentId(documentId);
      asset.setName(name == null || name.isBlank() ? document.getName() : name.trim());
    } else {
      throw new ServiceException("Unsupported asset type");
    }
    asset.setDescription(description);
    asset.setUpdatedAt(java.time.LocalDateTime.now());
    asset.setUpdatedBy(actor);
    return assetService.update(asset);
  }

  /** Deletes CMS metadata only; Document Library files remain intact. */
  @Transactional(rollbackFor = Exception.class)
  public void deleteAsset(Long id) throws ServiceException {
    requiredAsset(id);
    for (var block : pageComponents.findAll()) {
      if (references(id, block.getPrimaryAssetId(), block.getSecondaryAssetIds()) || embeddedReference(id, block.getBody())) {
        throw new ServiceException("This asset is used by a page component. Remove its references before deleting it.");
      }
    }
    for (var block : contentComponents.findAll()) {
      if (references(id, block.getPrimaryAssetId(), block.getSecondaryAssetIds()) || embeddedReference(id, block.getBody())) {
        throw new ServiceException("This asset is used by content component " + block.getComponentKey()
            + ". Remove its references before deleting it.");
      }
    }
    assetService.delete(id);
  }

  private AssetDTO requiredAsset(Long id) throws ServiceException {
    AssetDTO asset = assetService.get(id);
    if (asset == null) throw new ServiceException("CMS asset not found: " + id);
    return asset;
  }

  private boolean references(Long id, Long primary, String secondary) {
    if (id.equals(primary)) return true;
    if (secondary == null || secondary.isBlank()) return false;
    for (String token : secondary.replace("[", "").replace("]", "").split(",")) {
      if (id.toString().equals(token.trim())) return true;
    }
    return false;
  }

  private boolean embeddedReference(Long id, String body) {
    if (body == null) return false;
    return org.jsoup.Jsoup.parseBodyFragment(body).select("img[data-cms-asset-id]").stream()
        .anyMatch(image -> id.toString().equals(image.attr("data-cms-asset-id")));
  }

  public List<ResolvedCmsAsset> findPublishedImages() throws ServiceException {
    List<ResolvedCmsAsset> images = new java.util.ArrayList<>();
    for (AssetDTO asset : assetService.findByAssetTypeAndStatus(AssetAssetType.DOCUMENT, AssetStatus.PUBLISHED)) {
      ResolvedCmsAsset image = resolve(asset.getId());
      if (image != null && image.url() != null && image.contentType() != null
          && image.contentType().toLowerCase(Locale.ROOT).startsWith("image/")) images.add(image);
    }
    images.sort(java.util.Comparator.comparing(ResolvedCmsAsset::name,
        java.util.Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)));
    return images;
  }

  public String youtubeVideoId(String value) throws ServiceException {
    if (value == null || value.isBlank()) {
      throw new ServiceException("YouTube URL is required");
    }
    try {
      URI uri = new URI(value.trim());
      String host = Optional.ofNullable(uri.getHost())
          .map(h -> h.toLowerCase(Locale.ROOT))
          .orElse("");
      if (!YOUTUBE_HOSTS.contains(host)) {
        throw new ServiceException("Only YouTube URLs are supported");
      }
      String id = "youtu.be".equals(host)
          ? firstPathSegment(uri.getPath())
          : queryParameter(uri.getRawQuery(), "v");
      if (id == null || !YOUTUBE_ID.matcher(id).matches()) {
        throw new ServiceException("YouTube URL does not contain a valid video ID");
      }
      return id;
    } catch (URISyntaxException ex) {
      throw new ServiceException("Invalid YouTube URL", ex);
    }
  }

  public ResolvedCmsAsset resolve(Long id) throws ServiceException {
    if (id == null) {
      return null;
    }
    AssetDTO asset = assetService.get(id);
    if (asset == null || asset.getStatus() != AssetStatus.PUBLISHED) {
      return null;
    }
    if (asset.getAssetType() == AssetAssetType.YOUTUBE_VIDEO) {
      String videoId = youtubeVideoId(asset.getExternalUrl());
      return new ResolvedCmsAsset(
          asset.getId(), asset.getAssetType(), asset.getName(), asset.getDescription(),
          "video/youtube", asset.getExternalUrl(),
          "https://www.youtube-nocookie.com/embed/" + videoId);
    }
    if (asset.getAssetType() == AssetAssetType.DOCUMENT) {
      DocumentFileDTO document = documentFile(asset.getDocumentId());
      if (document == null) {
        return null;
      }
      return new ResolvedCmsAsset(
          asset.getId(), asset.getAssetType(), asset.getName(), asset.getDescription(),
          document.getMimeType(), documentUrlProvider.urlFor(document), null);
    }
    return null;
  }

  public Map<Long, ResolvedCmsAsset> resolveAssets(Collection<Long> ids) throws ServiceException {
    Map<Long, ResolvedCmsAsset> resolved = new LinkedHashMap<>();
    if (ids == null) {
      return resolved;
    }
    for (Long id : ids) {
      ResolvedCmsAsset asset = resolve(id);
      if (asset != null) {
        resolved.put(id, asset);
      }
    }
    return resolved;
  }

  public void validateAssetIds(Collection<Long> ids) throws ServiceException {
    if (ids == null) {
      return;
    }
    for (Long id : ids) {
      if (resolve(id) == null) {
        throw new ServiceException("Published CMS asset not found: " + id);
      }
    }
  }

  public ResolvedCmsAsset findPublishedYoutubeByVideoId(String videoId) throws ServiceException {
    if (videoId == null || !YOUTUBE_ID.matcher(videoId).matches()) {
      return null;
    }
    for (AssetDTO asset : assetService.findByAssetTypeAndStatus(
        AssetAssetType.YOUTUBE_VIDEO, AssetStatus.PUBLISHED)) {
      if (videoId.equals(asset.getExternalId())) {
        return resolve(asset.getId());
      }
    }
    return null;
  }

  private DocumentFileDTO documentFile(Long documentId) throws ServiceException {
    if (documentId == null) {
      return null;
    }
    try {
      return documentFileService.get(documentId);
    } catch (com.github.hwc2243.documentlibrary.service.ServiceException ex) {
      throw new ServiceException("Unable to resolve document file: " + documentId, ex);
    }
  }

  private String firstPathSegment(String path) {
    if (path == null || path.isBlank()) {
      return null;
    }
    String value = path.startsWith("/") ? path.substring(1) : path;
    int slash = value.indexOf('/');
    return slash < 0 ? value : value.substring(0, slash);
  }

  private String queryParameter(String query, String name) {
    if (query == null) {
      return null;
    }
    for (String part : query.split("&")) {
      String[] pair = part.split("=", 2);
      if (pair.length == 2 && name.equals(pair[0])) {
        return pair[1];
      }
    }
    return null;
  }
}
