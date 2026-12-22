package com.github.hwc2243.cms.service;



import com.github.hwc2243.cms.dto.PageDTO;
import com.github.hwc2243.cms.entity.PageEntity;
import java.util.List;
import java.util.Set;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.SubclassMapping;

@Mapper(componentModel = "spring")
public interface PageMapper {

  @Named("pageDefault")
  @Mapping(target = "parentPageId", source = "parentPage.id")
  PageDTO toDto(PageEntity entity);

  @Named("pageShallow")
  PageDTO toDtoShallow(PageEntity entity);



  PageEntity toEntity(PageDTO dto);

  @IterableMapping(qualifiedByName = "pageDefault")
  List<PageDTO> toDtos(List<PageEntity> entities);

  @IterableMapping(qualifiedByName = "pageShallow")
  List<PageDTO> toDtosShallow(List<PageEntity> entities);

  List<PageEntity> toEntities(List<PageDTO> dtos);
}
