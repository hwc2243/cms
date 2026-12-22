package com.github.hwc2243.cms.service;

import com.github.hwc2243.cms.dto.PageDTO;
import java.util.List;

/** Published page plus the hierarchy needed by a host-rendered navigation view. */
public record PublishedPageNavigation(
    RenderedPage page,
    List<PageDTO> breadcrumbs,
    List<PageDTO> children) {
}
