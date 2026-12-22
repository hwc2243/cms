package com.github.hwc2243.cms.service.base;

import com.github.hwc2243.cms.dto.base.BasePageDTO;
import com.github.hwc2243.cms.dto.PageDTO;
import com.github.hwc2243.cms.entity.base.BasePageEntity;
import com.github.hwc2243.cms.entity.PageEntity;
import com.github.hwc2243.cms.model.base.Multitenant;
import com.github.hwc2243.cms.model.PageStatus;
import com.github.hwc2243.cms.persistence.base.BasePagePersistence;
import com.github.hwc2243.cms.persistence.PagePersistence;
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

public abstract class BasePageServiceImpl<D extends PageDTO & Multitenant, E extends PageEntity & Multitenant, ID>
  extends MultitenantServiceImpl
  implements BasePageService<D, ID> {

  @Autowired
  private BasePagePersistence<E, ID> basePagePersistence;

  @Autowired
  protected PagePersistence pagePersistence;

  @Autowired(required = false)
  protected ServiceEventBus serviceEventBus;


    @Override
  @Transactional
  public D create (D dto) throws ServiceException
  {
    if (!hasAccess(dto)) {
      throw new ServiceException("Access denied for creating page");
    }
    
    E entity = toEntity(dto);
    E saved = basePagePersistence.save(entity);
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
      throw new ServiceException("Access denied for deleting page with id = " + id);
    }
    
    basePagePersistence.deleteById(id);
    if (deletedDto != null) {
      publishCrudEvent(CrudOperation.DELETED, deletedDto);
    }
  }
  
  @Override
  public List<D> findAll () throws ServiceException
  {
    List<E> entities = basePagePersistence.findByOrganizationId(tenantDiscriminator.getOrganizationId());
    return toDtos(entities);
  }

  @Override
  public D fetchByParentPageIdAndSlug (Long parentPageId, String slug)
  {
	return toDto(basePagePersistence.findFirstByOrganizationIdAndParentPageIdAndSlug(tenantDiscriminator.getOrganizationId(),parentPageId, slug));
  }

  @Override
  public List<D> findByStatus (PageStatus status)
  {
	return toDtos(basePagePersistence.findByOrganizationIdAndStatus(tenantDiscriminator.getOrganizationId(),status));
  }

  @Override
  public List<D> findByParentPageIdAndStatus (Long parentPageId, PageStatus status)
  {
	return toDtos(basePagePersistence.findByOrganizationIdAndParentPageIdAndStatus(tenantDiscriminator.getOrganizationId(),parentPageId, status));
  }


  @Override
  public D get (ID id) throws ServiceException
  {
    Optional<E> optional = basePagePersistence.findById(id);

    if (optional.isPresent()) {
      if (!hasAccess(optional.get())) {
		throw new ServiceException("Access denied for page with id = " + id);
	  }
	}
    return optional.isEmpty() ? null : toDto(optional.get());
  }

  
  @Override
  @Transactional
  public D update (D dto) throws ServiceException
  {
    if (!hasAccess(dto)) {
      throw new ServiceException("Access denied for updating page with id = " + dto.getId());
    }
    E entity = toEntity(dto);
    E saved = basePagePersistence.save(entity);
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
      publishEvent(new EntityCrudEvent<D>(operation, "page", dto.getId(), dto));
    }
  }

  protected abstract E toEntity (D dto);
  protected abstract List<E> toEntities (List<D> dtos);

  protected abstract D toDto (E entity);
  protected abstract List<D> toDtos (List<E> entities);
}
