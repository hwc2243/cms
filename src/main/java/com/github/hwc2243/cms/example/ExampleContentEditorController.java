package com.github.hwc2243.cms.example;

import com.github.hwc2243.cms.dto.PageComponentDTO;
import com.github.hwc2243.cms.model.PageComponentBlockType;
import com.github.hwc2243.cms.model.PageComponentContentState;
import com.github.hwc2243.cms.service.PageComponentService;
import com.github.hwc2243.cms.service.ContentManagementService;
import com.github.hwc2243.cms.service.ContentRenderer;
import com.github.hwc2243.cms.service.ServiceException;
import java.util.Objects;
import org.springframework.stereotype.Controller;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ExampleContentEditorController {

  private final PageComponentService blockService;
  private final ContentManagementService contentManagementService;
  private final ContentRenderer contentRenderer;

  public ExampleContentEditorController(
      PageComponentService blockService,
      ContentManagementService contentManagementService,
      ContentRenderer contentRenderer) {
    this.blockService = blockService;
    this.contentManagementService = contentManagementService;
    this.contentRenderer = contentRenderer;
  }

  @PostMapping("/edit")
  @CacheEvict(cacheNames = "publishedContent", key = "'welcome'")
  public String saveDraft(
      @RequestParam("blockId") Long blockId,
      @RequestParam("body") String body,
      RedirectAttributes attributes) throws ServiceException {
    saveDraftContent(blockId, body);
    attributes.addFlashAttribute("message", "Draft saved. Publish to make it live.");
    return "redirect:/";
  }

  private void saveDraftContent(Long blockId, String body) throws ServiceException {
    PageComponentDTO block = blockService.get(blockId);
    if (block == null) {
      throw new IllegalArgumentException("Example block not found: " + blockId);
    }
    PageComponentDTO draft = block;
    if (block.getContentState() == PageComponentContentState.PUBLISHED) {
      draft = new PageComponentDTO();
      draft.setPageId(block.getPageId());
      draft.setOrganizationId(block.getOrganizationId());
      draft.setSortOrder(block.getSortOrder());
      draft.setBlockType(block.getBlockType());
      draft.setHeading(block.getHeading());
      draft.setPrimaryAssetId(block.getPrimaryAssetId());
      draft.setSecondaryAssetIds(block.getSecondaryAssetIds());
      draft.setMetadataJson(block.getMetadataJson());
      draft.setVisible(block.getVisible());
      draft.setContentState(PageComponentContentState.DRAFT);
    }
    draft.setBody(draft.getBlockType() == PageComponentBlockType.RICH_TEXT
        ? contentRenderer.richText(body)
        : body);
    if (draft.getId() == null) {
      blockService.create(draft);
    } else {
      blockService.update(draft);
    }
  }

  @PostMapping("/publish")
  public String publish(
      @RequestParam(value = "blockId", required = false) Long blockId,
      @RequestParam(value = "body", required = false) String body,
      RedirectAttributes attributes) throws ServiceException {
    if (blockId != null && body != null) {
      saveDraftContent(blockId, body);
    }
    var page = contentManagementService.getPublishedPage("welcome");
    if (page == null) {
      throw new IllegalArgumentException("Example page not found");
    }
    contentManagementService.publishPage(page.id(), "example");
    attributes.addFlashAttribute("message", "Draft published.");
    return "redirect:/";
  }

  @PostMapping("/draft/delete")
  @CacheEvict(cacheNames = "publishedContent", key = "'welcome'")
  public String deleteDraft(
      @RequestParam("draftId") Long draftId,
      RedirectAttributes attributes) throws ServiceException {
    PageComponentDTO draft = blockService.get(draftId);
    if (draft != null && draft.getContentState() == PageComponentContentState.DRAFT) {
      blockService.delete(draftId);
      attributes.addFlashAttribute("message", "Draft deleted.");
    } else {
      // A stale preview must never be allowed to delete published content.
      attributes.addFlashAttribute("message", "No unpublished draft was deleted.");
    }
    return "redirect:/";
  }
}
