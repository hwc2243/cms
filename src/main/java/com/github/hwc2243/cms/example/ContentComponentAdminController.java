package com.github.hwc2243.cms.example;

import com.github.hwc2243.cms.controller.AbstractContentComponentAdminController;
import com.github.hwc2243.cms.controller.CmsAdminAuthorization;
import com.github.hwc2243.cms.service.AssetService;
import com.github.hwc2243.cms.service.ContentComponentManagementService;
import com.github.hwc2243.cms.service.ContentComponentService;
import com.github.hwc2243.cms.service.PageComponentService;
import com.github.hwc2243.cms.service.PageService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/** Demonstration content-component administration route. */
@Controller
@RequestMapping("/admin/components")
public class ContentComponentAdminController extends AbstractContentComponentAdminController {

  public ContentComponentAdminController(
      ContentComponentService componentService,
      ContentComponentManagementService managementService,
      PageComponentService pageComponentService,
      PageService pageService,
      AssetService assetService,
      CmsAdminAuthorization authorization,
      com.github.hwc2243.cms.service.ContentFormatConverter formatConverter) {
    super(componentService, managementService, pageComponentService, pageService, assetService,
        authorization, formatConverter);
  }

  @Override
  public String getCurrentActor() {
    return "example-admin";
  }
}
