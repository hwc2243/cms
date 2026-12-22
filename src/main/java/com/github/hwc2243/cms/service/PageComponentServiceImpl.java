package com.github.hwc2243.cms.service;

import com.github.hwc2243.cms.dto.PageComponentDTO;
import com.github.hwc2243.cms.entity.ContentComponentEntity;
import com.github.hwc2243.cms.entity.PageComponentEntity;
import com.github.hwc2243.cms.entity.PageEntity;
import com.github.hwc2243.cms.persistence.ContentComponentPersistence;
import com.github.hwc2243.cms.persistence.PagePersistence;
import com.github.hwc2243.cms.service.base.BasePageComponentServiceImpl;
import java.util.Collection;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PageComponentServiceImpl
  extends BasePageComponentServiceImpl<PageComponentDTO, PageComponentEntity,Long>
  implements PageComponentService
{
  
  @Autowired
  protected PageComponentMapper pageComponentMapper;

  @Autowired
  protected PagePersistence pagePersistence;
  @Autowired
  protected ContentComponentPersistence contentComponentPersistence;
  
  protected PageComponentEntity toEntity (PageComponentDTO dto) {
    PageComponentEntity entity = pageComponentMapper.toEntity(dto);
    entity.setPage(dto.getPageId() == null
        ? null
        : pagePersistence.getReferenceById(dto.getPageId()));
    entity.setContentComponent(dto.getContentComponentId() == null
        ? null
        : contentComponentPersistence.getReferenceById(dto.getContentComponentId()));
    return entity;
  }
  
  protected List<PageComponentEntity> toEntities (List<PageComponentDTO> dtos) {
    return pageComponentMapper.toEntities(dtos);
  }

  protected PageComponentDTO toDto (PageComponentEntity entity) {
    return pageComponentMapper.toDto(entity);
  }
  
  protected List<PageComponentDTO> toDtos (List<PageComponentEntity> entities) {
    return pageComponentMapper.toDtos(entities);
  }

}
