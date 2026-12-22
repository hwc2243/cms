package com.github.hwc2243.cms.service.base;

import com.github.hwc2243.cms.dto.base.BasePageComponentDTO;
import com.github.hwc2243.cms.dto.PageComponentDTO;
import com.github.hwc2243.cms.entity.base.BasePageComponentEntity;
import com.github.hwc2243.cms.entity.PageComponentEntity;
import com.github.hwc2243.cms.model.base.Multitenant;
import com.github.hwc2243.cms.model.PageComponentBlockType;
import com.github.hwc2243.cms.model.PageComponentContentState;
import com.github.hwc2243.cms.persistence.base.BasePageComponentPersistence;
import com.github.hwc2243.cms.persistence.PageComponentPersistence;
import com.github.hwc2243.cms.service.base.MultitenantServiceImpl;
import com.github.hwc2243.cms.service.event.CrudOperation;
import com.github.hwc2243.cms.service.event.EntityCrudEvent;
import com.github.hwc2243.cms.service.event.ServiceEvent;
import com.github.hwc2243.cms.service.event.ServiceEventBus;
import com.github.hwc2243.cms.service.ServiceException;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

public abstract class BasePageComponentServiceImpl<D extends PageComponentDTO & Multitenant, E extends PageComponentEntity & Multitenant, ID>
  extends MultitenantServiceImpl
  implements BasePageComponentService<D, ID> {

  @Autowired
  private BasePageComponentPersistence<E, ID> basePageComponentPersistence;

  @Autowired
  protected PageComponentPersistence pageComponentPersistence;

  @Autowired(required = false)
  protected ServiceEventBus serviceEventBus;


    @Override
  @Transactional
  public D create (D dto) throws ServiceException
  {
    if (!hasAccess(dto)) {
      throw new ServiceException("Access denied for creating pageComponent");
    }
    
    E entity = toEntity(dto);
    E saved = basePageComponentPersistence.save(entity);
    D savedDto = toDto(saved);
    publishCrudEvent(CrudOperation.CREATED, savedDto);
    return savedDto;
  }
  
  @Override
  @Transactional
  public void delete (ID id) throws ServiceException
  {
    D deletedDto = serviceEventBus == null ? null : get(id);
    try {
      get(id);
    } catch (ServiceException ex) {
      throw new ServiceException("Access denied for deleting pageComponent with id = " + id);
    }
    
    basePageComponentPersistence.deleteById(id);
    if (deletedDto != null) {
      publishCrudEvent(CrudOperation.DELETED, deletedDto);
    }
  }
  
  @Override
  public List<D> findAll () throws ServiceException
  {
    List<E> entities = basePageComponentPersistence.findByOrganizationId(tenantDiscriminator.getOrganizationId());
    return toDtos(entities);
  }

  @Override
  public List<D> findByPageIdAndContentStateAndSortOrder (Long pageId, PageComponentContentState contentState, Integer sortOrder)
  {
	return toDtos(basePageComponentPersistence.findByOrganizationIdAndPageIdAndContentStateAndSortOrder(tenantDiscriminator.getOrganizationId(),pageId, contentState, sortOrder));
  }


  @Override
  public D get (ID id) throws ServiceException
  {
    Optional<E> optional = basePageComponentPersistence.findById(id);

    if (optional.isPresent()) {
      if (!hasAccess(optional.get())) {
		throw new ServiceException("Access denied for pageComponent with id = " + id);
	  }
	}
    return optional.isEmpty() ? null : toDto(optional.get());
  }

  @Override
  public List<D> findByContentComponentId (Long contentComponentId)
  {
    return toDtos(basePageComponentPersistence.findByOrganizationIdAndContentComponent_Id(tenantDiscriminator.getOrganizationId(), contentComponentId));
  }
  
  @Override
  @Transactional
  public D update (D dto) throws ServiceException
  {
    if (!hasAccess(dto)) {
      throw new ServiceException("Access denied for updating pageComponent with id = " + dto.getId());
    }
    E entity = toEntity(dto);
    E saved = basePageComponentPersistence.save(entity);
    D savedDto = toDto(saved);
    publishCrudEvent(CrudOperation.UPDATED, savedDto);
    return savedDto;
  }

  protected void publishEvent (ServiceEvent event)
  {
    if (serviceEventBus != null) {
      serviceEventBus.publish(event);
    }
  }

  protected void publishCrudEvent (CrudOperation operation, D dto)
  {
    if (dto != null) {
      publishEvent(new EntityCrudEvent<D>(operation, "pageComponent", dto.getId(), dto));
    }
  }

  protected abstract E toEntity (D dto);
  protected abstract List<E> toEntities (List<D> dtos);

  protected abstract D toDto (E entity);
  protected abstract List<D> toDtos (List<E> entities);
}
