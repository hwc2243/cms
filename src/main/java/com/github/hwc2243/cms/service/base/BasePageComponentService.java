package com.github.hwc2243.cms.service.base;


import com.github.hwc2243.cms.dto.base.BasePageComponentDTO;
import com.github.hwc2243.cms.model.PageComponentBlockType;
import com.github.hwc2243.cms.model.PageComponentContentState;
import com.github.hwc2243.cms.service.ServiceException;
import java.util.List;

public interface BasePageComponentService<D extends BasePageComponentDTO, ID> extends EntityService<D, ID> {

	public List<D> findByPageIdAndContentStateAndSortOrder (Long pageId, PageComponentContentState contentState, Integer sortOrder);
	public List<D> findByContentComponentId (Long contentComponentId);
}
