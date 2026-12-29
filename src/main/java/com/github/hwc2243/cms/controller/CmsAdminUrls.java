package com.github.hwc2243.cms.controller;

/** Immutable URL contract shared by the CMS administration controllers/views. */
public final class CmsAdminUrls {

  private final String pages;
  private final String assets;
  private final String components;
  private final String siteHome;

  public CmsAdminUrls(String pages, String assets, String siteHome) {
    this(pages, assets, "/admin/components", siteHome);
  }

  public CmsAdminUrls(String pages, String assets, String components, String siteHome) {
    this.pages = normalize(pages);
    this.assets = normalize(assets);
    this.components = normalize(components);
    this.siteHome = siteHome == null || siteHome.isBlank() ? "/" : siteHome;
  }

  public String getPages() {
    return pages;
  }

  public String getNewPage() {
    return pages + "/new";
  }

  public String getCreateAndPublishPage() { return pages + "/create-and-publish"; }

  public String getPageOrder() { return pages + "/order"; }

  public String pageMove(Long pageId) { return page(pageId) + "/move"; }

  public String getAssets() {
    return assets;
  }

  public String getComponents() {
    return components;
  }

  public String getNewComponent() {
    return components + "/new";
  }

  public String component(Long componentId) {
    return components + "/" + componentId;
  }

  public String componentDraft(Long componentId) {
    return component(componentId) + "/draft";
  }

  public String componentPublish(Long componentId) {
    return component(componentId) + "/publish";
  }

  public String componentArchive(Long componentId) {
    return component(componentId) + "/archive";
  }

  public String getSiteHome() {
    return siteHome;
  }

  public String page(Long pageId) {
    return pages + "/" + pageId;
  }

  public String pageDraft(Long pageId) {
    return page(pageId) + "/draft";
  }

  public String pagePreview(Long pageId) {
    return page(pageId) + "/preview";
  }

  public String pagePublish(Long pageId) {
    return page(pageId) + "/publish";
  }

  public String pageSaveAndPublish(Long pageId) {
    return page(pageId) + "/save-and-publish";
  }

  public String pageArchive(Long pageId) {
    return page(pageId) + "/archive";
  }

  public String youtubeAsset() {
    return assets + "/youtube";
  }

  public String newYoutubeAsset() { return youtubeAsset() + "/new"; }

  public String newDocumentAsset() { return documentAsset() + "/new"; }

  public String asset(Long id) { return assets + "/" + id; }

  public String assetDelete(Long id) { return asset(id) + "/delete"; }

  public String documentAsset() {
    return assets + "/document";
  }

  private String normalize(String path) {
    if (path == null || path.isBlank() || "/".equals(path)) {
      return "";
    }
    String value = path.startsWith("/") ? path : "/" + path;
    return value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
  }
}
