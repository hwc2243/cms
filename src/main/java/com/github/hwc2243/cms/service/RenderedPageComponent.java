package com.github.hwc2243.cms.service;

import com.github.hwc2243.cms.model.PageComponentBlockType;
import java.util.List;

public record RenderedPageComponent(
    Long id,
    Integer sortOrder,
    PageComponentBlockType blockType,
    String heading,
    String source,
    String html,
    ResolvedCmsAsset primaryAsset,
    List<ResolvedCmsAsset> secondaryAssets,
    String metadataJson,
    Boolean visible,
    Long draftId,
    boolean draftAvailable,
    boolean draft
) {
}
