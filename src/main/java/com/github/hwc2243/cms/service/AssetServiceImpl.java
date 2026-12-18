package com.github.hwc2243.cms.service;

import com.github.hwc2243.cms.dto.AssetDTO;
import com.github.hwc2243.cms.entity.AssetEntity;
import com.github.hwc2243.cms.service.base.BaseAssetServiceImpl;
import java.util.Collection;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AssetServiceImpl
  extends BaseAssetServiceImpl<AssetDTO, AssetEntity,Long>
  implements AssetService
{
  
  @Autowired
  protected AssetMapper assetMapper;

  
  protected AssetEntity toEntity (AssetDTO dto) {
    AssetEntity entity = assetMapper.toEntity(dto);
    return entity;
  }
  
  protected List<AssetEntity> toEntities (List<AssetDTO> dtos) {
    return assetMapper.toEntities(dtos);
  }

  protected AssetDTO toDto (AssetEntity entity) {
    return assetMapper.toDto(entity);
  }
  
  protected List<AssetDTO> toDtos (List<AssetEntity> entities) {
    return assetMapper.toDtos(entities);
  }

}
