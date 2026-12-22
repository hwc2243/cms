package com.github.hwc2243.cms.service.base;


import com.github.hwc2243.cms.dto.base.BasePageDTO;
import com.github.hwc2243.cms.model.PageStatus;
import com.github.hwc2243.cms.service.ServiceException;
import java.time.LocalDateTime;
import java.util.List;

public interface BasePageService<D extends BasePageDTO, ID> extends EntityService<D, ID> {

	public D fetchByParentPageIdAndSlug (Long parentPageId, String slug);

	public List<D> findByStatus (PageStatus status);

	public List<D> findByParentPageIdAndStatus (Long parentPageId, PageStatus status);
}
