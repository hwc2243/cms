package com.github.hwc2243.cms.service.base;


import com.github.hwc2243.cms.dto.base.BaseContentComponentDTO;
import com.github.hwc2243.cms.model.ContentComponentBlockType;
import com.github.hwc2243.cms.model.ContentComponentStatus;
import com.github.hwc2243.cms.service.ServiceException;
import java.time.LocalDateTime;
import java.util.List;

public interface BaseContentComponentService<D extends BaseContentComponentDTO, ID> extends EntityService<D, ID> {

	public D fetchByComponentKey (String componentKey);

	public List<D> findByStatus (ContentComponentStatus status);
}
