package com.github.hwc2243.cms.service;

import com.github.hwc2243.cms.model.ContentComponentBlockType;

/** Published content component prepared for rendering by a host application. */
public record RenderedContentComponent(
    Long id,
    String key,
    String title,
    ContentComponentBlockType blockType,
    String heading,
    String html,
    ResolvedCmsAsset primaryAsset,
    String metadataJson) {
}
