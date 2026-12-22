package com.github.hwc2243.cms.service.base;

import com.github.hwc2243.cms.dto.base.BaseContentComponentDTO;
import com.github.hwc2243.cms.dto.ContentComponentDTO;
import com.github.hwc2243.cms.entity.base.BaseContentComponentEntity;
import com.github.hwc2243.cms.entity.ContentComponentEntity;
import com.github.hwc2243.cms.model.base.Multitenant;
import com.github.hwc2243.cms.model.ContentComponentBlockType;
import com.github.hwc2243.cms.model.ContentComponentStatus;
import com.github.hwc2243.cms.persistence.base.BaseContentComponentPersistence;
import com.github.hwc2243.cms.persistence.ContentComponentPersistence;
import com.github.hwc2243.cms.service.base.MultitenantServiceImpl;
import com.github.hwc2243.cms.service.event.CrudOperation;
import com.github.hwc2243.cms.service.event.EntityCrudEvent;
import com.github.hwc2243.cms.service.event.ServiceEvent;
import com.github.hwc2243.cms.service.event.ServiceEventBus;
import com.github.hwc2243.cms.service.ServiceException;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

public abstract class BaseContentComponentServiceImpl<D extends ContentComponentDTO & Multitenant, E extends ContentComponentEntity & Multitenant, ID>
  extends MultitenantServiceImpl
  implements BaseContentComponentService<D, ID> {

  @Autowired
  private BaseContentComponentPersistence<E, ID> baseContentComponentPersistence;

  @Autowired
  protected ContentComponentPersistence contentComponentPersistence;

  @Autowired(required = false)
  protected ServiceEventBus serviceEventBus;


    @Override
  @Transactional
  public D create (D dto) throws ServiceException
  {
    if (!hasAccess(dto)) {
      throw new ServiceException("Access denied for creating contentComponent");
    }
    
    E entity = toEntity(dto);
    E saved = baseContentComponentPersistence.save(entity);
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
      throw new ServiceException("Access denied for deleting contentComponent with id = " + id);
    }
    
    baseContentComponentPersistence.deleteById(id);
    if (deletedDto != null) {
      publishCrudEvent(CrudOperation.DELETED, deletedDto);
    }
  }
  
  @Override
  public List<D> findAll () throws ServiceException
  {
    List<E> entities = baseContentComponentPersistence.findByOrganizationId(tenantDiscriminator.getOrganizationId());
    return toDtos(entities);
  }

  @Override
  public D fetchByComponentKey (String componentKey)
  {
	return toDto(baseContentComponentPersistence.findFirstByOrganizationIdAndComponentKey(tenantDiscriminator.getOrganizationId(),componentKey));
  }

  @Override
  public List<D> findByStatus (ContentComponentStatus status)
  {
	return toDtos(baseContentComponentPersistence.findByOrganizationIdAndStatus(tenantDiscriminator.getOrganizationId(),status));
  }


  @Override
  public D get (ID id) throws ServiceException
  {
    Optional<E> optional = baseContentComponentPersistence.findById(id);

    if (optional.isPresent()) {
      if (!hasAccess(optional.get())) {
		throw new ServiceException("Access denied for contentComponent with id = " + id);
	  }
	}
    return optional.isEmpty() ? null : toDto(optional.get());
  }

  
  @Override
  @Transactional
  public D update (D dto) throws ServiceException
  {
    if (!hasAccess(dto)) {
      throw new ServiceException("Access denied for updating contentComponent with id = " + dto.getId());
    }
    E entity = toEntity(dto);
    E saved = baseContentComponentPersistence.save(entity);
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
      publishEvent(new EntityCrudEvent<D>(operation, "contentComponent", dto.getId(), dto));
    }
  }

  protected abstract E toEntity (D dto);
  protected abstract List<E> toEntities (List<D> dtos);

  protected abstract D toDto (E entity);
  protected abstract List<D> toDtos (List<E> entities);
}
