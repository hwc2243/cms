package com.github.hwc2243.cms.example;

import com.github.hwc2243.cms.service.PageComponentInput;
import com.github.hwc2243.cms.service.ContentDraftRequest;
import com.github.hwc2243.cms.service.ContentManagementService;
import com.github.hwc2243.cms.service.ServiceException;
import com.github.hwc2243.cms.model.PageComponentBlockType;
import com.github.hwc2243.cms.service.PageService;
import com.github.hwc2243.cms.service.CmsAssetService;
import com.github.hwc2243.cms.service.ResolvedCmsAsset;
import com.github.hwc2243.cms.dto.AssetDTO;
import com.github.hwc2243.cms.dto.PageComponentDTO;
import com.github.hwc2243.cms.model.PageComponentContentState;
import com.github.hwc2243.cms.service.PageComponentService;
import com.github.hwc2243.cms.service.TenantDiscriminator;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class ExampleContentInitializer implements CommandLineRunner {

  private final PageService pageService;
  private final ContentManagementService contentManagementService;
  private final CmsAssetService cmsAssetService;
  private final PageComponentService pageComponentService;
  private final TenantDiscriminator tenantDiscriminator;

  public ExampleContentInitializer(
      PageService pageService,
      ContentManagementService contentManagementService,
      CmsAssetService cmsAssetService,
      PageComponentService pageComponentService,
      TenantDiscriminator tenantDiscriminator) {
    this.pageService = pageService;
    this.contentManagementService = contentManagementService;
    this.cmsAssetService = cmsAssetService;
    this.pageComponentService = pageComponentService;
    this.tenantDiscriminator = tenantDiscriminator;
  }

  @Override
  public void run(String... args) throws ServiceException {
    String videoId = cmsAssetService.youtubeVideoId(
        "https://www.youtube.com/watch?v=sXRoZ8epfzA&list=PLKKte-2unCd6zYcQPvi-_stxWG4MgXLWV&index=4");
    ResolvedCmsAsset existingVideo = cmsAssetService.findPublishedYoutubeByVideoId(videoId);
    Long videoAssetId;
    if (existingVideo == null) {
      AssetDTO videoAsset = cmsAssetService.createYoutubeAsset(
          "27 Basic Movements",
          "27 Basic Movements",
          "https://www.youtube.com/watch?v=sXRoZ8epfzA&list=PLKKte-2unCd6zYcQPvi-_stxWG4MgXLWV&index=4",
          "example");
      videoAssetId = videoAsset.getId();
    } else {
      videoAssetId = existingVideo.id();
    }
    var existingPage = pageService.fetchByParentPageIdAndSlug(null, "welcome");
    if (existingPage != null) {
      ensureVideoComponent(existingPage.getId(), videoAssetId);
      return;
    }

    ContentDraftRequest request = new ContentDraftRequest(
        "welcome",
        "CMS Example",
        "A standalone example of the reusable CMS module.",
        java.util.List.of(new PageComponentInput(
            0,
            PageComponentBlockType.MARKDOWN,
            "Welcome",
            "# Welcome\n\nThis page is rendered from **Markdown** by the CMS module.\n\n- ServiceBuilder persistence\n- Server-side rendering\n- Sanitized HTML output",
            null,
            null,
            null,
            true),
        new PageComponentInput(
            1,
            PageComponentBlockType.RICH_TEXT,
            "WYSIWYG content",
            "<p>This block uses a <strong>visual Tiptap editor</strong> and stores sanitized HTML.</p><ul><li>Bold and italic text</li><li>Lists and links</li></ul>",
            null,
            null,
            null,
            true),
        new PageComponentInput(
            2,
            PageComponentBlockType.VIDEO,
            "27 Basic Movements",
            null,
            videoAssetId,
            null,
            null,
            true)));

    var page = contentManagementService.createDraft(request, "example");
    contentManagementService.publishPage(page.getId(), "example");
  }

  private void ensureVideoComponent(Long pageId, Long assetId) throws ServiceException {
    boolean alreadyPresent = pageComponentService.findAll().stream()
        .anyMatch(component -> component.getPageId().equals(pageId)
            && component.getBlockType() == PageComponentBlockType.VIDEO
            && assetId.equals(component.getPrimaryAssetId()));
    if (alreadyPresent) {
      return;
    }
    PageComponentDTO component = new PageComponentDTO();
    component.setPageId(pageId);
    component.setOrganizationId(tenantDiscriminator.getOrganizationId());
    component.setSortOrder(pageComponentService.findAll().stream()
        .filter(candidate -> candidate.getPageId().equals(pageId))
        .map(PageComponentDTO::getSortOrder)
        .filter(java.util.Objects::nonNull)
        .max(Integer::compareTo)
        .orElse(-1) + 1);
    component.setBlockType(PageComponentBlockType.VIDEO);
    component.setHeading("27 Basic Movements");
    component.setPrimaryAssetId(assetId);
    component.setVisible(true);
    component.setContentState(PageComponentContentState.PUBLISHED);
    pageComponentService.create(component);
  }
}
