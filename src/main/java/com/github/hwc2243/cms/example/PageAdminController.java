package com.github.hwc2243.cms.example;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import com.github.hwc2243.cms.controller.AbstractPageAdminController;
import com.github.hwc2243.cms.controller.CmsAdminAuthorization;
import com.github.hwc2243.cms.service.AssetService;
import com.github.hwc2243.cms.service.ContentManagementService;
import com.github.hwc2243.cms.service.PageComponentService;
import com.github.hwc2243.cms.service.PageService;

@Controller
@RequestMapping("/admin/pages")
public class PageAdminController extends AbstractPageAdminController {
	public PageAdminController (
			PageService pageService,
		      PageComponentService componentService,
		      ContentManagementService contentManagementService,
		      AssetService assetService,
		      CmsAdminAuthorization authorization,
		      com.github.hwc2243.cms.service.ContentFormatConverter formatConverter,
		      com.github.hwc2243.cms.service.PageOrderingService orderingService)
	{
		super(pageService, componentService, contentManagementService, assetService, authorization, formatConverter, orderingService);
	}

	@Override
	public String getCurrentActor() {
		return "demo-actor";
	}
}
