package com.github.hwc2243.cms.service;

import com.github.hwc2243.cms.model.AssetAssetType;

/** Safe, provider-neutral asset data for rendering. */
public record ResolvedCmsAsset(
    Long id,
    AssetAssetType assetType,
    String name,
    String description,
    String contentType,
    String url,
    String embedUrl
) {
}
