package com.github.hwc2243.cms.example;

import com.github.hwc2243.cms.dto.PageComponentDTO;
import com.github.hwc2243.cms.dto.PageDTO;
import com.github.hwc2243.cms.model.PageComponentBlockType;
import com.github.hwc2243.cms.model.PageComponentContentState;
import com.github.hwc2243.cms.service.PageComponentService;
import com.github.hwc2243.cms.service.ContentManagementService;
import com.github.hwc2243.cms.service.RenderedPage;
import com.github.hwc2243.cms.service.PageService;
import com.github.hwc2243.cms.service.ContentRenderer;
import com.github.hwc2243.cms.service.ServiceException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class ExampleContentController {

  private final ContentManagementService contentManagementService;
  private final PageComponentService blockService;
  private final PageService pageService;
  private final ContentRenderer contentRenderer;

  public ExampleContentController(
      ContentManagementService contentManagementService,
      PageComponentService blockService,
      PageService pageService,
      ContentRenderer contentRenderer) {
    this.contentManagementService = contentManagementService;
    this.blockService = blockService;
    this.pageService = pageService;
    this.contentRenderer = contentRenderer;
  }

  @GetMapping("/")
  public String home(Model model) {
    try {
      RenderedPage page = contentManagementService.getPublishedPage("welcome");
      if (page == null) {
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Example page not found");
      }
      model.addAttribute("page", page);
      model.addAttribute("draftPreview", false);
      return "example/index";
    } catch (ServiceException ex) {
      throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
          "Unable to load example page", ex);
    }
  }

  @GetMapping("/edit")
  public String edit(@RequestParam("blockId") Long blockId, Model model) {
    try {
      PageComponentDTO block = blockService.get(blockId);
      if (block == null) {
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Example block not found");
      }
      if (block.getContentState() == PageComponentContentState.PUBLISHED) {
        Long pageId = block.getPageId();
        Integer sortOrder = block.getSortOrder();
        block = blockService.findAll().stream()
            .filter(candidate -> candidate.getContentState() == PageComponentContentState.DRAFT)
            .filter(candidate -> java.util.Objects.equals(candidate.getPageId(), pageId))
            .filter(candidate -> java.util.Objects.equals(candidate.getSortOrder(), sortOrder))
            .findFirst()
            .orElse(block);
      }
      PageDTO page = pageService.get(block.getPageId());
      if (page == null) {
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Example page not found");
      }
      model.addAttribute("page", page);
      model.addAttribute("block", block);
      model.addAttribute("richText", block.getBlockType() == PageComponentBlockType.RICH_TEXT);
      model.addAttribute("editorBody", block.getBlockType() == PageComponentBlockType.RICH_TEXT
          ? contentRenderer.richText(block.getBody()) : block.getBody());
      return "example/edit";
    } catch (ServiceException ex) {
      throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
          "Unable to load example block", ex);
    }
  }

  @GetMapping("/preview")
  public String preview(@RequestParam("blockId") Long blockId, Model model) {
    try {
      PageComponentDTO block = blockService.get(blockId);
      if (block == null) {
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Example block not found");
      }
      if (block.getContentState() == PageComponentContentState.PUBLISHED) {
        Long pageId = block.getPageId();
        Integer sortOrder = block.getSortOrder();
        boolean hasDraft = blockService.findAll().stream()
            .anyMatch(candidate -> candidate.getContentState() == PageComponentContentState.DRAFT
                && java.util.Objects.equals(candidate.getPageId(), pageId)
                && java.util.Objects.equals(candidate.getSortOrder(), sortOrder));
        if (!hasDraft) {
          throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No unpublished draft exists");
        }
      }
      RenderedPage page = contentManagementService.previewPage(block.getPageId());
      model.addAttribute("page", page);
      model.addAttribute("draftPreview", true);
      return "example/index";
    } catch (ServiceException ex) {
      throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
          "Unable to load draft preview", ex);
    }
  }

  private Long requiredPageId() throws ServiceException {
    var page = contentManagementService.getPublishedPage("welcome");
    if (page == null) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Example page not found");
    }
    return page.id();
  }
}
