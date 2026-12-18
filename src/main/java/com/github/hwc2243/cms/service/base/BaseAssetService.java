package com.github.hwc2243.cms.service.base;


import com.github.hwc2243.cms.dto.base.BaseAssetDTO;
import com.github.hwc2243.cms.model.AssetAssetType;
import com.github.hwc2243.cms.model.AssetStatus;
import com.github.hwc2243.cms.service.ServiceException;
import java.time.LocalDateTime;
import java.util.List;

public interface BaseAssetService<D extends BaseAssetDTO, ID> extends EntityService<D, ID> {

	public List<D> findByAssetTypeAndStatus (AssetAssetType assetType, AssetStatus status);
}
