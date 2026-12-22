package com.github.hwc2243.cms.service;

import com.github.hwc2243.cms.dto.PageDTO;
import com.github.hwc2243.cms.entity.PageEntity;
import com.github.hwc2243.cms.persistence.PagePersistence;
import com.github.hwc2243.cms.service.base.BasePageServiceImpl;
import java.util.Collection;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PageServiceImpl
  extends BasePageServiceImpl<PageDTO, PageEntity,Long>
  implements PageService
{
  
  @Autowired
  protected PageMapper pageMapper;

  @Autowired
  protected PagePersistence parentPagePersistence;
  
  protected PageEntity toEntity (PageDTO dto) {
    PageEntity entity = pageMapper.toEntity(dto);
    entity.setParentPage(dto.getParentPageId() == null
        ? null
        : parentPagePersistence.getReferenceById(dto.getParentPageId()));
    return entity;
  }
  
  protected List<PageEntity> toEntities (List<PageDTO> dtos) {
    return pageMapper.toEntities(dtos);
  }

  protected PageDTO toDto (PageEntity entity) {
    return pageMapper.toDto(entity);
  }
  
  protected List<PageDTO> toDtos (List<PageEntity> entities) {
    return pageMapper.toDtos(entities);
  }

}
