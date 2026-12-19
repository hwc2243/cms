package com.github.hwc2243.cms.example;

import com.github.hwc2243.cms.dto.PageComponentDTO;
import com.github.hwc2243.cms.dto.PageDTO;
import com.github.hwc2243.cms.dto.AssetDTO;
import com.github.hwc2243.cms.model.PageComponentBlockType;
import com.github.hwc2243.cms.service.ContentDraftRequest;
import com.github.hwc2243.cms.service.ContentManagementService;
import com.github.hwc2243.cms.service.AssetService;
import com.github.hwc2243.cms.service.PageComponentInput;
import com.github.hwc2243.cms.service.PageComponentService;
import com.github.hwc2243.cms.service.PageService;
import com.github.hwc2243.cms.service.RenderedPage;
import com.github.hwc2243.cms.service.ServiceException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Demonstration page-level authoring UI. A host application must secure this
 * route with its own ROLE_ADMIN/ROLE_CONTENT_EDITOR policy.
 */
@Controller
@RequestMapping("/admin/pages")
public class PageAdminController {

  private static final String DEMO_ACTOR = "admin-demo";

  private final PageService pageService;
  private final PageComponentService componentService;
  private final ContentManagementService contentManagementService;
  private final AssetService assetService;

  public PageAdminController(
      PageService pageService,
      PageComponentService componentService,
      ContentManagementService contentManagementService,
      AssetService assetService) {
    this.pageService = pageService;
    this.componentService = componentService;
    this.contentManagementService = contentManagementService;
    this.assetService = assetService;
  }

  @GetMapping
  public String list(Model model) throws ServiceException {
    model.addAttribute("pages", pageService.findAll());
    return "admin/pages";
  }

  @GetMapping("/new")
  public String createForm(Model model) throws ServiceException {
    model.addAttribute("page", new PageDTO());
    model.addAttribute("components", List.of());
    model.addAttribute("assets", publishedAssets());
    model.addAttribute("newPage", true);
    return "admin/page-edit";
  }

  @PostMapping
  public String create(
      @RequestParam("slug") String slug,
      @RequestParam("title") String title,
      @RequestParam(value = "summary", required = false, defaultValue = "") String summary,
      @RequestParam(value = "componentType", required = false) List<String> componentType,
      @RequestParam(value = "heading", required = false) List<String> heading,
      @RequestParam(value = "body", required = false) List<String> body,
      @RequestParam(value = "primaryAssetId", required = false) List<String> primaryAssetId,
      RedirectAttributes attributes) throws ServiceException {
    try {
      ContentDraftRequest request = new ContentDraftRequest(
          slug, title, summary, inputs(componentType, heading, body, primaryAssetId));
      PageDTO page = contentManagementService.createDraft(request, DEMO_ACTOR);
      attributes.addFlashAttribute("message", "Draft page created.");
      return "redirect:/admin/pages/" + page.getId();
    } catch (ServiceException ex) {
      attributes.addFlashAttribute("error", ex.getMessage());
      return "redirect:/admin/pages/new";
    }
  }

  @GetMapping("/{pageId}")
  public String edit(@PathVariable("pageId") Long pageId, Model model) throws ServiceException {
    PageDTO page = requiredPage(pageId);
    model.addAttribute("page", page);
    model.addAttribute("components", editableComponents(pageId));
    model.addAttribute("assets", publishedAssets());
    model.addAttribute("newPage", false);
    return "admin/page-edit";
  }

  @PostMapping("/{pageId}/draft")
  public String saveDraft(
      @PathVariable("pageId") Long pageId,
      @RequestParam("slug") String slug,
      @RequestParam("title") String title,
      @RequestParam(value = "summary", required = false, defaultValue = "") String summary,
      @RequestParam(value = "componentType", required = false) List<String> componentType,
      @RequestParam(value = "heading", required = false) List<String> heading,
      @RequestParam(value = "body", required = false) List<String> body,
      @RequestParam(value = "primaryAssetId", required = false) List<String> primaryAssetId,
      RedirectAttributes attributes) throws ServiceException {
    try {
      contentManagementService.updateDraft(pageId,
          new ContentDraftRequest(slug, title, summary,
              inputs(componentType, heading, body, primaryAssetId)), DEMO_ACTOR);
      attributes.addFlashAttribute("message", "Draft saved.");
    } catch (ServiceException ex) {
      attributes.addFlashAttribute("error", ex.getMessage());
    }
    return "redirect:/admin/pages/" + pageId;
  }

  @PostMapping("/{pageId}/publish")
  public String publish(@PathVariable("pageId") Long pageId, RedirectAttributes attributes)
      throws ServiceException {
    contentManagementService.publishPage(pageId, DEMO_ACTOR);
    attributes.addFlashAttribute("message", "Page published.");
    return "redirect:/admin/pages/" + pageId;
  }

  @PostMapping("/{pageId}/archive")
  public String archive(@PathVariable("pageId") Long pageId, RedirectAttributes attributes)
      throws ServiceException {
    contentManagementService.archivePage(pageId, DEMO_ACTOR);
    attributes.addFlashAttribute("message", "Page archived.");
    return "redirect:/admin/pages";
  }

  @GetMapping("/{pageId}/preview")
  public String preview(@PathVariable("pageId") Long pageId, Model model) throws ServiceException {
    RenderedPage page = contentManagementService.previewPage(pageId);
    if (page == null) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Page not found");
    }
    model.addAttribute("page", page);
    model.addAttribute("draftPreview", true);
    return "admin/page-preview";
  }

  private PageDTO requiredPage(Long pageId) throws ServiceException {
    PageDTO page = pageService.get(pageId);
    if (page == null) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Page not found");
    }
    return page;
  }

  private List<AssetDTO> publishedAssets() throws ServiceException {
    return assetService.findAll().stream()
        .filter(asset -> asset.getStatus()
            == com.github.hwc2243.cms.model.AssetStatus.PUBLISHED)
        .sorted(Comparator.comparing(AssetDTO::getName,
            Comparator.nullsLast(Comparator.naturalOrder())))
        .toList();
  }

  private List<PageComponentDTO> editableComponents(Long pageId) throws ServiceException {
    List<PageComponentDTO> drafts = componentService.findAll().stream()
        .filter(component -> Objects.equals(component.getPageId(), pageId))
        .filter(component -> component.getContentState()
            == com.github.hwc2243.cms.model.PageComponentContentState.DRAFT)
        .sorted(componentOrder())
        .toList();
    if (!drafts.isEmpty()) {
      return drafts;
    }
    return componentService.findAll().stream()
        .filter(component -> Objects.equals(component.getPageId(), pageId))
        .filter(component -> component.getContentState()
            == com.github.hwc2243.cms.model.PageComponentContentState.PUBLISHED)
        .sorted(componentOrder())
        .toList();
  }

  private Comparator<PageComponentDTO> componentOrder() {
    return Comparator.comparing(PageComponentDTO::getSortOrder,
        Comparator.nullsLast(Comparator.naturalOrder()));
  }

  private List<PageComponentInput> inputs(
      List<String> types,
      List<String> headings,
      List<String> bodies,
      List<String> assetIds) throws ServiceException {
    List<String> safeTypes = types == null ? List.of() : types;
    List<PageComponentInput> inputs = new ArrayList<>();
    for (int index = 0; index < safeTypes.size(); index++) {
      PageComponentBlockType type;
      try {
        type = PageComponentBlockType.valueOf(safeTypes.get(index));
      } catch (IllegalArgumentException ex) {
        throw new ServiceException("Unsupported page component type: " + safeTypes.get(index), ex);
      }
      inputs.add(new PageComponentInput(
          index,
          type,
          valueAt(headings, index),
          valueAt(bodies, index),
          longAt(assetIds, index),
          null,
          null,
          true));
    }
    return inputs;
  }

  private String valueAt(List<String> values, int index) {
    return values != null && index < values.size() ? values.get(index) : null;
  }

  private Long longAt(List<String> values, int index) throws ServiceException {
    String value = valueAt(values, index);
    if (value == null || value.isBlank()) {
      return null;
    }
    try {
      return Long.valueOf(value);
    } catch (NumberFormatException ex) {
      throw new ServiceException("Asset ID must be numeric: " + value, ex);
    }
  }
}
