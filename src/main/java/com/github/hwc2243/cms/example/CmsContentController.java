package com.github.hwc2243.cms.example;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import com.github.hwc2243.cms.service.ContentManagementService;
import com.github.hwc2243.cms.service.PageService;

/** Concrete public content route used by the standalone CMS example. */
@Controller
@RequestMapping("/content")
public class CmsContentController extends com.github.hwc2243.cms.controller.CmsContentController {

  public CmsContentController(
      PageService pageService,
      ContentManagementService contentManagementService,
      com.github.hwc2243.cms.service.CmsNavigationService navigationService) {
    super(pageService, contentManagementService, navigationService);
  }
}
