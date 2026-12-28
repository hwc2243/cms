package com.github.hwc2243.cms.controller;

import com.github.hwc2243.cms.dto.PageDTO;
import com.github.hwc2243.cms.model.PageStatus;
import com.github.hwc2243.cms.service.ContentManagementService;
import com.github.hwc2243.cms.service.PageService;
import com.github.hwc2243.cms.service.PublishedPageNavigation;
import com.github.hwc2243.cms.service.RenderedPage;
import com.github.hwc2243.cms.service.ServiceException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

/**
 * Reusable public content-rendering controller.
 *
 * <p>The CMS module supplies the rendering workflow, while the host application
 * supplies a concrete controller with its own route and may override the
 * {@code cms/page} and {@code cms/empty} templates from its classpath.</p>
 */
public abstract class CmsContentController {

  private final PageService pageService;
  private final ContentManagementService contentManagementService;
  private final com.github.hwc2243.cms.service.CmsNavigationService navigationService;

  public CmsContentController(
      PageService pageService,
      ContentManagementService contentManagementService,
      com.github.hwc2243.cms.service.CmsNavigationService navigationService) {
    this.pageService = pageService;
    this.contentManagementService = contentManagementService;
    this.navigationService = navigationService;
  }

  @GetMapping({"", "/", "/{*path}"})
  public String page(
      @PathVariable(name = "path", required = false) String path,
      Model model) throws ServiceException {
    List<PageDTO> pages = pageService.findByParentPageIdAndStatus(null, PageStatus.PUBLISHED).stream()
        .sorted(com.github.hwc2243.cms.service.PageOrder.DTO).toList();

    if (pages.isEmpty()) {
      return "cms/empty";
    }

    String selectedPath = path == null || path.isBlank() ? pages.get(0).getSlug() : path;
    selectedPath = selectedPath.replaceAll("^/+|/+$", "");
    PublishedPageNavigation navigation =
        contentManagementService.resolvePublishedNavigation(selectedPath);
    if (navigation == null) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND,
          "Published page not found: " + selectedPath);
    }

    model.addAttribute("pages", pages);
    model.addAttribute("navigationPages", navigationService.publishedTree());
    model.addAttribute("currentPage", navigation.page());
    model.addAttribute("breadcrumbs", navigation.breadcrumbs());
    model.addAttribute("children", navigation.children());
    model.addAttribute("currentPath", selectedPath);
    return "cms/page";
  }
}
