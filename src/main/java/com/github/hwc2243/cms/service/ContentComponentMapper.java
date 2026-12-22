package com.github.hwc2243.cms.service;



import com.github.hwc2243.cms.dto.ContentComponentDTO;
import com.github.hwc2243.cms.entity.ContentComponentEntity;
import java.util.List;
import java.util.Set;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.SubclassMapping;

@Mapper(componentModel = "spring")
public interface ContentComponentMapper {

  @Named("contentComponentDefault")
  ContentComponentDTO toDto(ContentComponentEntity entity);

  @Named("contentComponentShallow")
  ContentComponentDTO toDtoShallow(ContentComponentEntity entity);



  ContentComponentEntity toEntity(ContentComponentDTO dto);

  @IterableMapping(qualifiedByName = "contentComponentDefault")
  List<ContentComponentDTO> toDtos(List<ContentComponentEntity> entities);

  @IterableMapping(qualifiedByName = "contentComponentShallow")
  List<ContentComponentDTO> toDtosShallow(List<ContentComponentEntity> entities);

  List<ContentComponentEntity> toEntities(List<ContentComponentDTO> dtos);
}
