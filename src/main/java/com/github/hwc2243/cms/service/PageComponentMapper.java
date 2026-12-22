package com.github.hwc2243.cms.service;



import com.github.hwc2243.cms.dto.ContentComponentDTO;
import com.github.hwc2243.cms.dto.PageComponentDTO;
import com.github.hwc2243.cms.dto.PageDTO;
import com.github.hwc2243.cms.entity.ContentComponentEntity;
import com.github.hwc2243.cms.entity.PageComponentEntity;
import com.github.hwc2243.cms.entity.PageEntity;
import java.util.List;
import java.util.Set;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.SubclassMapping;

@Mapper(componentModel = "spring")
public interface PageComponentMapper {

  @Named("pageComponentDefault")
  @Mapping(target = "pageId", source = "page.id")
  @Mapping(target = "contentComponentId", source = "contentComponent.id")
  PageComponentDTO toDto(PageComponentEntity entity);

  @Named("pageComponentShallow")
  PageComponentDTO toDtoShallow(PageComponentEntity entity);



  PageComponentEntity toEntity(PageComponentDTO dto);

  @IterableMapping(qualifiedByName = "pageComponentDefault")
  List<PageComponentDTO> toDtos(List<PageComponentEntity> entities);

  @IterableMapping(qualifiedByName = "pageComponentShallow")
  List<PageComponentDTO> toDtosShallow(List<PageComponentEntity> entities);

  List<PageComponentEntity> toEntities(List<PageComponentDTO> dtos);
}
