package com.github.hwc2243.cms.service;

import com.github.hwc2243.cms.model.PageStatus;
import java.time.LocalDateTime;
import java.util.List;

public record RenderedPage(
    Long id,
    String slug,
    String title,
    String summary,
    PageStatus status,
    Integer version,
    LocalDateTime publishedAt,
    List<RenderedPageComponent> components,
    String seoTitle,
    String metaDescription
) {
}
