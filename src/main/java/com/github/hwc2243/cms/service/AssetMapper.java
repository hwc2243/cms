package com.github.hwc2243.cms.service;



import com.github.hwc2243.cms.dto.AssetDTO;
import com.github.hwc2243.cms.entity.AssetEntity;
import java.util.List;
import java.util.Set;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.SubclassMapping;

@Mapper(componentModel = "spring")
public interface AssetMapper {

  @Named("assetDefault")
  AssetDTO toDto(AssetEntity entity);

  @Named("assetShallow")
  AssetDTO toDtoShallow(AssetEntity entity);



  AssetEntity toEntity(AssetDTO dto);

  @IterableMapping(qualifiedByName = "assetDefault")
  List<AssetDTO> toDtos(List<AssetEntity> entities);

  @IterableMapping(qualifiedByName = "assetShallow")
  List<AssetDTO> toDtosShallow(List<AssetEntity> entities);

  List<AssetEntity> toEntities(List<AssetDTO> dtos);
}
