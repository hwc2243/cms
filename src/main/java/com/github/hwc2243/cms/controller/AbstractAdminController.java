package com.github.hwc2243.cms.controller;

import org.springframework.beans.factory.annotation.Value;

public abstract class AbstractAdminController {
	protected CmsAdminUrls cmsAdminUrls;

	@Value("${cms.adminAssetsPath:/admin/assets}")
	protected String adminAssetsPath;

	@Value("${cms.adminComponentsPath:/admin/components}")
	protected String adminComponentsPath;

	@Value("${cms.adminPagesPath:/admin/pages}")
	protected String adminPagesPath;

	@Value("${cms.siteHomePath:/}")
	protected String siteHomePath;

	protected CmsAdminUrls adminUrls() {
		return new CmsAdminUrls(adminPagesPath, adminAssetsPath, adminComponentsPath, siteHomePath);
	}
}
