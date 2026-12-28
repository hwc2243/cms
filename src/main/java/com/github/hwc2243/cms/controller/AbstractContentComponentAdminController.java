package com.github.hwc2243.cms.controller;

import com.github.hwc2243.cms.dto.AssetDTO;
import com.github.hwc2243.cms.dto.ContentComponentDTO;
import com.github.hwc2243.cms.dto.PageComponentDTO;
import com.github.hwc2243.cms.dto.PageDTO;
import com.github.hwc2243.cms.model.ContentComponentBlockType;
import com.github.hwc2243.cms.service.AssetService;
import com.github.hwc2243.cms.service.ContentComponentManagementService;
import com.github.hwc2243.cms.service.ContentComponentService;
import com.github.hwc2243.cms.service.PageComponentService;
import com.github.hwc2243.cms.service.PageService;
import com.github.hwc2243.cms.service.ServiceException;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Reusable administration workflow for standalone and page-referenced components. */
public abstract class AbstractContentComponentAdminController extends AbstractAdminController {

  private final ContentComponentService componentService;
  private final ContentComponentManagementService managementService;
  private final PageComponentService pageComponentService;
  private final PageService pageService;
  private final AssetService assetService;
  private final CmsAdminAuthorization authorization;
  private final com.github.hwc2243.cms.service.ContentFormatConverter formatConverter;

  protected AbstractContentComponentAdminController(
      ContentComponentService componentService,
      ContentComponentManagementService managementService,
      PageComponentService pageComponentService,
      PageService pageService,
      AssetService assetService,
      CmsAdminAuthorization authorization,
      com.github.hwc2243.cms.service.ContentFormatConverter formatConverter) {
	  
    this.componentService = componentService;
    this.managementService = managementService;
    this.pageComponentService = pageComponentService;
    this.pageService = pageService;
    this.assetService = assetService;
    this.authorization = authorization;
    this.formatConverter = formatConverter;
  }

  public abstract String getCurrentActor();

  public record FormatRequest(String source, String fromType, String toType, Long componentId) {}

  @PostMapping("/convert")
  @org.springframework.web.bind.annotation.ResponseBody
  public Map<String, String> convert(@org.springframework.web.bind.annotation.RequestBody FormatRequest request)
      throws ServiceException {
    authorization.require(CmsAdminAction.MANAGE_CONTENT_COMPONENTS, request.componentId());
    if (request.componentId() != null) requiredComponent(request.componentId());
    try {
      ContentComponentBlockType.valueOf(request.fromType());
      ContentComponentBlockType.valueOf(request.toType());
    } catch (IllegalArgumentException | NullPointerException ex) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported content format");
    }
    return Map.of("content", formatConverter.convert(request.source(), request.fromType(), request.toType()));
  }

  @GetMapping
  public String list(Model model) throws ServiceException {
    authorization.require(CmsAdminAction.VIEW_CONTENT_COMPONENTS, null);
    List<ContentComponentDTO> components = componentService.findAll().stream()
        .sorted(Comparator.comparing(ContentComponentDTO::getComponentKey,
            Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
        .toList();
    Map<Long, List<PageDTO>> usages = usages(components);
    model.addAttribute("components", components);
    model.addAttribute("componentUsages", usages);
    model.addAttribute("pageComponents", pageComponentsWithoutReusableContent());
    model.addAttribute("pages", pageService.findAll());
    model.addAttribute("adminUrls", adminUrls());
    return "admin/components";
  }

  @GetMapping("/new")
  public String createForm(Model model) throws ServiceException {
    authorization.require(CmsAdminAction.MANAGE_CONTENT_COMPONENTS, null);
    model.addAttribute("component", new ContentComponentDTO());
    model.addAttribute("newComponent", true);
    addEditorModel(model);
    return "admin/component-edit";
  }

  @GetMapping("/{componentId}")
  public String edit(@PathVariable("componentId") Long componentId, Model model)
      throws ServiceException {
    authorization.require(CmsAdminAction.MANAGE_CONTENT_COMPONENTS, componentId);
    model.addAttribute("component", requiredComponent(componentId));
    model.addAttribute("newComponent", false);
    addEditorModel(model);
    return "admin/component-edit";
  }

  @PostMapping
  public String create(
      @RequestParam("componentKey") String componentKey,
      @RequestParam("title") String title,
      @RequestParam("blockType") String blockType,
      @RequestParam(value = "heading", required = false, defaultValue = "") String heading,
      @RequestParam(value = "body", required = false, defaultValue = "") String body,
      @RequestParam(value = "primaryAssetId", required = false) Long primaryAssetId,
      @RequestParam(value = "metadataJson", required = false, defaultValue = "") String metadataJson,
      RedirectAttributes attributes) throws ServiceException {
    authorization.require(CmsAdminAction.MANAGE_CONTENT_COMPONENTS, null);
    try {
      ContentComponentDTO component = formComponent(componentKey, title, blockType, heading, body,
          primaryAssetId, metadataJson);
      ContentComponentDTO saved = managementService.createDraft(component, getCurrentActor());
      attributes.addFlashAttribute("message", "Draft content component created.");
      return "redirect:" + adminUrls().component(saved.getId());
    } catch (ServiceException ex) {
      attributes.addFlashAttribute("error", ex.getMessage());
      return "redirect:" + adminUrls().getNewComponent();
    }
  }

  @PostMapping("/{componentId}/draft")
  public String saveDraft(
      @PathVariable("componentId") Long componentId,
      @RequestParam("componentKey") String componentKey,
      @RequestParam("title") String title,
      @RequestParam("blockType") String blockType,
      @RequestParam(value = "heading", required = false, defaultValue = "") String heading,
      @RequestParam(value = "body", required = false, defaultValue = "") String body,
      @RequestParam(value = "primaryAssetId", required = false) Long primaryAssetId,
      @RequestParam(value = "metadataJson", required = false, defaultValue = "") String metadataJson,
      RedirectAttributes attributes) throws ServiceException {
    authorization.require(CmsAdminAction.MANAGE_CONTENT_COMPONENTS, componentId);
    try {
      ContentComponentDTO component = formComponent(componentKey, title, blockType, heading, body,
          primaryAssetId, metadataJson);
      component.setId(componentId);
      managementService.updateDraft(component, getCurrentActor());
      attributes.addFlashAttribute("message", "Draft content component saved.");
    } catch (ServiceException ex) {
      attributes.addFlashAttribute("error", ex.getMessage());
    }
    return "redirect:" + adminUrls().component(componentId);
  }

  @PostMapping("/{componentId}/publish")
  public String publish(@PathVariable("componentId") Long componentId,
      RedirectAttributes attributes) throws ServiceException {
    authorization.require(CmsAdminAction.MANAGE_CONTENT_COMPONENTS, componentId);
    try {
      managementService.publish(componentId, getCurrentActor());
      attributes.addFlashAttribute("message", "Content component published.");
    } catch (ServiceException ex) {
      attributes.addFlashAttribute("error", ex.getMessage());
    }
    return "redirect:" + adminUrls().component(componentId);
  }

  @PostMapping("/{componentId}/archive")
  public String archive(@PathVariable("componentId") Long componentId,
      RedirectAttributes attributes) throws ServiceException {
    authorization.require(CmsAdminAction.MANAGE_CONTENT_COMPONENTS, componentId);
    ContentComponentDTO component = requiredComponent(componentId);
    component.setStatus(com.github.hwc2243.cms.model.ContentComponentStatus.ARCHIVED);
    component.setUpdatedBy(getCurrentActor());
    componentService.update(component);
    attributes.addFlashAttribute("message", "Content component archived.");
    return "redirect:" + adminUrls().getComponents();
  }

  private void addEditorModel(Model model) throws ServiceException {
    model.addAttribute("assets", assetService.findAll().stream()
        .filter(asset -> asset.getStatus() == com.github.hwc2243.cms.model.AssetStatus.PUBLISHED)
        .sorted(Comparator.comparing(AssetDTO::getName,
            Comparator.nullsLast(Comparator.naturalOrder())))
        .toList());
    model.addAttribute("adminUrls", adminUrls());
  }

  private ContentComponentDTO requiredComponent(Long id) throws ServiceException {
    ContentComponentDTO component = componentService.get(id);
    if (component == null) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Content component not found");
    }
    return component;
  }

  private ContentComponentDTO formComponent(String key, String title, String blockType,
      String heading, String body, Long primaryAssetId, String metadataJson)
      throws ServiceException {
    ContentComponentDTO component = new ContentComponentDTO();
    component.setComponentKey(key);
    component.setTitle(title);
    try {
      component.setBlockType(ContentComponentBlockType.valueOf(blockType));
    } catch (IllegalArgumentException ex) {
      throw new ServiceException("Unsupported content component type: " + blockType, ex);
    }
    component.setHeading(heading);
    component.setBody(body);
    component.setPrimaryAssetId(primaryAssetId);
    component.setMetadataJson(metadataJson);
    return component;
  }

  private Map<Long, List<PageDTO>> usages(List<ContentComponentDTO> components)
      throws ServiceException {
    Map<Long, PageDTO> pages = new HashMap<>();
    for (PageDTO page : pageService.findAll()) pages.put(page.getId(), page);
    Map<Long, List<PageDTO>> usages = new HashMap<>();
    for (PageComponentDTO block : pageComponentService.findAll()) {
      if (block.getContentComponentId() != null && pages.containsKey(block.getPageId())) {
        usages.computeIfAbsent(block.getContentComponentId(), ignored -> new java.util.ArrayList<>())
            .add(pages.get(block.getPageId()));
      }
    }
    return usages;
  }

  private List<PageComponentDTO> pageComponentsWithoutReusableContent() throws ServiceException {
    return pageComponentService.findAll().stream()
        .filter(block -> block.getContentComponentId() == null)
        .toList();
  }
}
