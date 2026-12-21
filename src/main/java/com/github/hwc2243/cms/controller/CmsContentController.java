package com.github.hwc2243.cms.controller;

import com.github.hwc2243.cms.dto.PageDTO;
import com.github.hwc2243.cms.model.PageStatus;
import com.github.hwc2243.cms.service.ContentManagementService;
import com.github.hwc2243.cms.service.PageService;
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

  public CmsContentController(
      PageService pageService,
      ContentManagementService contentManagementService) {
    this.pageService = pageService;
    this.contentManagementService = contentManagementService;
  }

  @GetMapping({"", "/", "/{slug}"})
  public String page(
      @PathVariable(name = "slug", required = false) String slug,
      Model model) throws ServiceException {
    List<PageDTO> pages = pageService.findByStatus(PageStatus.PUBLISHED);

    if (pages.isEmpty()) {
      return "cms/empty";
    }

    String selectedSlug = slug == null ? pages.get(0).getSlug() : slug;
    RenderedPage currentPage = contentManagementService.getPublishedPage(selectedSlug);
    if (currentPage == null) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND,
          "Published page not found: " + selectedSlug);
    }

    model.addAttribute("pages", pages);
    model.addAttribute("currentPage", currentPage);
    return "cms/page";
  }
}
