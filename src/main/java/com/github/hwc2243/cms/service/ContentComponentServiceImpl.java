package com.github.hwc2243.cms.service;

import com.github.hwc2243.cms.dto.ContentComponentDTO;
import com.github.hwc2243.cms.entity.ContentComponentEntity;
import com.github.hwc2243.cms.service.base.BaseContentComponentServiceImpl;
import java.util.Collection;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ContentComponentServiceImpl
  extends BaseContentComponentServiceImpl<ContentComponentDTO, ContentComponentEntity,Long>
  implements ContentComponentService
{
  
  @Autowired
  protected ContentComponentMapper contentComponentMapper;

  
  protected ContentComponentEntity toEntity (ContentComponentDTO dto) {
    ContentComponentEntity entity = contentComponentMapper.toEntity(dto);
    return entity;
  }
  
  protected List<ContentComponentEntity> toEntities (List<ContentComponentDTO> dtos) {
    return contentComponentMapper.toEntities(dtos);
  }

  protected ContentComponentDTO toDto (ContentComponentEntity entity) {
    return contentComponentMapper.toDto(entity);
  }
  
  protected List<ContentComponentDTO> toDtos (List<ContentComponentEntity> entities) {
    return contentComponentMapper.toDtos(entities);
  }

}
