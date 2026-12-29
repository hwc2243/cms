package com.github.hwc2243.cms.controller;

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

public abstract class AbstractPageAdminController extends AbstractAdminController {

  private final PageService pageService;
  private final PageComponentService componentService;
  private final ContentManagementService contentManagementService;
  private final AssetService assetService;
  private final CmsAdminAuthorization authorization;
  private final com.github.hwc2243.cms.service.ContentFormatConverter formatConverter;
  private final com.github.hwc2243.cms.service.PageOrderingService orderingService;

  public AbstractPageAdminController(
      PageService pageService,
      PageComponentService componentService,
      ContentManagementService contentManagementService,
      AssetService assetService,
      CmsAdminAuthorization authorization,
      com.github.hwc2243.cms.service.ContentFormatConverter formatConverter,
      com.github.hwc2243.cms.service.PageOrderingService orderingService) {
    this.pageService = pageService;
    this.componentService = componentService;
    this.contentManagementService = contentManagementService;
    this.assetService = assetService;
    this.authorization = authorization;
    this.formatConverter = formatConverter;
    this.orderingService = orderingService;
  }

  public abstract String getCurrentActor();

  public record PageFormatRequest(String source, String fromType, String toType, Long pageId) {}

  @PostMapping("/convert")
  @org.springframework.web.bind.annotation.ResponseBody
  public java.util.Map<String, String> convert(
      @org.springframework.web.bind.annotation.RequestBody PageFormatRequest request) throws ServiceException {
    authorization.require(request.pageId() == null ? CmsAdminAction.CREATE_DRAFT : CmsAdminAction.EDIT_DRAFT,
        request.pageId());
    if (request.pageId() != null) requiredPage(request.pageId());
    try {
      PageComponentBlockType.valueOf(request.fromType());
      PageComponentBlockType.valueOf(request.toType());
    } catch (IllegalArgumentException | NullPointerException ex) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported content format");
    }
    return java.util.Map.of("content", formatConverter.convert(request.source(), request.fromType(), request.toType()));
  }

  @GetMapping
  public String list(Model model) throws ServiceException {
    authorization.require(CmsAdminAction.VIEW_PAGES, null);
    model.addAttribute("pages", pageService.findAll());
    model.addAttribute("adminUrls", adminUrls());
    return "admin/pages";
  }

  @GetMapping("/order")
  public String order(Model model) throws ServiceException {
    authorization.require(CmsAdminAction.REORDER_PAGES, null);
    model.addAttribute("groups", orderingService.groups());
    model.addAttribute("adminUrls", adminUrls());
    return "admin/page-order";
  }

  @PostMapping("/{pageId}/move")
  public String move(@PathVariable("pageId") Long pageId,
      @RequestParam("direction") String direction, RedirectAttributes attributes) throws ServiceException {
    authorization.require(CmsAdminAction.REORDER_PAGES, pageId);
    try {
      orderingService.move(pageId, direction, getCurrentActor());
      attributes.addFlashAttribute("message", "Navigation order saved.");
    } catch (ServiceException ex) {
      attributes.addFlashAttribute("error", ex.getMessage());
    }
    return "redirect:" + adminUrls().getPageOrder();
  }

  @GetMapping("/new")
  public String createForm(Model model) throws ServiceException {
    authorization.require(CmsAdminAction.CREATE_DRAFT, null);
    model.addAttribute("page", new PageDTO());
    model.addAttribute("components", List.of());
    model.addAttribute("assets", publishedAssets());
    model.addAttribute("parentPages", pageService.findAll());
    model.addAttribute("newPage", true);
    model.addAttribute("adminUrls", adminUrls());
    return "admin/page-edit";
  }

  @PostMapping
  public String create(
      @RequestParam("slug") String slug,
      @RequestParam("title") String title,
      @RequestParam(value = "summary", required = false, defaultValue = "") String summary,
      @RequestParam(value = "parentPageId", required = false) Long parentPageId,
      @RequestParam(value = "seoTitle", required = false, defaultValue = "") String seoTitle,
      @RequestParam(value = "metaDescription", required = false, defaultValue = "") String metaDescription,
      jakarta.servlet.http.HttpServletRequest httpRequest,
      RedirectAttributes attributes) throws ServiceException {
    authorization.require(CmsAdminAction.CREATE_DRAFT, null);
    try {
      ContentDraftRequest request = new ContentDraftRequest(
          slug, title, summary, inputs(parameters(httpRequest, "componentType"),
              parameters(httpRequest, "heading"), parameters(httpRequest, "body"),
              parameters(httpRequest, "primaryAssetId")), parentPageId, seoTitle, metaDescription);
      PageDTO page = contentManagementService.createDraft(request, getCurrentActor());
      attributes.addFlashAttribute("message", "Draft page created.");
      return "redirect:" + adminUrls().page(page.getId());
    } catch (ServiceException ex) {
      attributes.addFlashAttribute("error", ex.getMessage());
      return "redirect:" + adminUrls().getNewPage();
    }
  }

  @PostMapping("/create-and-publish")
  public String createAndPublish(@RequestParam("slug") String slug, @RequestParam("title") String title,
      @RequestParam(value = "summary", required = false, defaultValue = "") String summary,
      @RequestParam(value = "parentPageId", required = false) Long parentPageId,
      @RequestParam(value = "seoTitle", required = false, defaultValue = "") String seoTitle,
      @RequestParam(value = "metaDescription", required = false, defaultValue = "") String metaDescription,
      jakarta.servlet.http.HttpServletRequest httpRequest, RedirectAttributes attributes) throws ServiceException {
    authorization.require(CmsAdminAction.CREATE_DRAFT, null);
    authorization.require(CmsAdminAction.PUBLISH, null);
    try {
      ContentDraftRequest request = new ContentDraftRequest(slug, title, summary,
          inputs(parameters(httpRequest, "componentType"), parameters(httpRequest, "heading"),
              parameters(httpRequest, "body"), parameters(httpRequest, "primaryAssetId")),
          parentPageId, seoTitle, metaDescription);
      PageDTO page = contentManagementService.createAndPublish(request, getCurrentActor());
      attributes.addFlashAttribute("message", "Page published.");
      return "redirect:" + adminUrls().page(page.getId());
    } catch (ServiceException ex) {
      attributes.addFlashAttribute("error", ex.getMessage());
      return "redirect:" + adminUrls().getNewPage();
    }
  }

  @GetMapping("/{pageId}")
  public String edit(@PathVariable("pageId") Long pageId, Model model) throws ServiceException {
    authorization.require(CmsAdminAction.EDIT_DRAFT, pageId);
    PageDTO page = requiredPage(pageId);
    model.addAttribute("page", contentManagementService.draftMetadata(page));
    model.addAttribute("components", editableComponents(pageId));
    model.addAttribute("assets", publishedAssets());
    model.addAttribute("parentPages", pageService.findAll());
    model.addAttribute("newPage", false);
    model.addAttribute("adminUrls", adminUrls());
    return "admin/page-edit";
  }

  @PostMapping("/{pageId}/draft")
  public String saveDraft(
      @PathVariable("pageId") Long pageId,
      @RequestParam("slug") String slug,
      @RequestParam("title") String title,
      @RequestParam(value = "summary", required = false, defaultValue = "") String summary,
      @RequestParam(value = "parentPageId", required = false) Long parentPageId,
      @RequestParam(value = "seoTitle", required = false, defaultValue = "") String seoTitle,
      @RequestParam(value = "metaDescription", required = false, defaultValue = "") String metaDescription,
      jakarta.servlet.http.HttpServletRequest httpRequest,
      RedirectAttributes attributes) throws ServiceException {
    authorization.require(CmsAdminAction.EDIT_DRAFT, pageId);
    try {
      contentManagementService.updateDraft(pageId,
          new ContentDraftRequest(slug, title, summary,
            inputs(parameters(httpRequest, "componentType"), parameters(httpRequest, "heading"),
                parameters(httpRequest, "body"), parameters(httpRequest, "primaryAssetId")), parentPageId,
              seoTitle, metaDescription), getCurrentActor());
      attributes.addFlashAttribute("message", "Draft saved.");
    } catch (ServiceException ex) {
      attributes.addFlashAttribute("error", ex.getMessage());
    }
    return "redirect:" + adminUrls().page(pageId);
  }

  @PostMapping("/{pageId}/save-and-publish")
  public String saveAndPublish(@PathVariable("pageId") Long pageId,
      @RequestParam("slug") String slug, @RequestParam("title") String title,
      @RequestParam(value = "summary", required = false, defaultValue = "") String summary,
      @RequestParam(value = "parentPageId", required = false) Long parentPageId,
      @RequestParam(value = "seoTitle", required = false, defaultValue = "") String seoTitle,
      @RequestParam(value = "metaDescription", required = false, defaultValue = "") String metaDescription,
      jakarta.servlet.http.HttpServletRequest httpRequest, RedirectAttributes attributes) throws ServiceException {
    authorization.require(CmsAdminAction.EDIT_DRAFT, pageId);
    authorization.require(CmsAdminAction.PUBLISH, pageId);
    try {
      ContentDraftRequest request = new ContentDraftRequest(slug, title, summary,
          inputs(parameters(httpRequest, "componentType"), parameters(httpRequest, "heading"),
              parameters(httpRequest, "body"), parameters(httpRequest, "primaryAssetId")),
          parentPageId, seoTitle, metaDescription);
      contentManagementService.saveAndPublish(pageId, request, getCurrentActor());
      attributes.addFlashAttribute("message", "Page published.");
    } catch (ServiceException ex) {
      attributes.addFlashAttribute("error", ex.getMessage());
    }
    return "redirect:" + adminUrls().page(pageId);
  }

  @PostMapping("/{pageId}/publish")
  public String publish(@PathVariable("pageId") Long pageId, RedirectAttributes attributes)
      throws ServiceException {
    authorization.require(CmsAdminAction.PUBLISH, pageId);
    try {
      contentManagementService.publishPage(pageId, getCurrentActor());
      attributes.addFlashAttribute("message", "Page published.");
    } catch (ServiceException ex) {
      attributes.addFlashAttribute("error", ex.getMessage());
    }
    return "redirect:" + adminUrls().page(pageId);
  }

  @PostMapping("/{pageId}/archive")
  public String archive(@PathVariable("pageId") Long pageId, RedirectAttributes attributes)
      throws ServiceException {
    authorization.require(CmsAdminAction.ARCHIVE, pageId);
    contentManagementService.archivePage(pageId, getCurrentActor());
    attributes.addFlashAttribute("message", "Page archived.");
    return "redirect:" + adminUrls().getPages();
  }

  @GetMapping("/{pageId}/preview")
  public String preview(@PathVariable("pageId") Long pageId, Model model) throws ServiceException {
    authorization.require(CmsAdminAction.PREVIEW, pageId);
    RenderedPage page = contentManagementService.previewPage(pageId);
    if (page == null) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Page not found");
    }
    model.addAttribute("page", page);
    model.addAttribute("draftPreview", true);
    model.addAttribute("adminUrls", adminUrls());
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

  private List<String> parameters(jakarta.servlet.http.HttpServletRequest request, String name) {
    String[] values = request.getParameterValues(name);
    return values == null ? List.of() : java.util.Arrays.asList(values);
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
