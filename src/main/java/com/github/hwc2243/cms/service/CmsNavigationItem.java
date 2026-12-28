package com.github.hwc2243.cms.service;

import java.util.List;

/** A published page with its full relative path and published descendants. */
public record CmsNavigationItem(Long id, String title, String path, List<CmsNavigationItem> children) {}
