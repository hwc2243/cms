package com.github.hwc2243.cms.service.base;

import com.github.hwc2243.cms.dto.AssetDTO;
import com.github.hwc2243.cms.dto.base.BaseAssetDTO;
import com.github.hwc2243.cms.entity.AssetEntity;
import com.github.hwc2243.cms.entity.base.BaseAssetEntity;
import com.github.hwc2243.cms.model.AssetAssetType;
import com.github.hwc2243.cms.model.AssetStatus;
import com.github.hwc2243.cms.model.base.Multitenant;
import com.github.hwc2243.cms.persistence.AssetPersistence;
import com.github.hwc2243.cms.persistence.base.BaseAssetPersistence;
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

public abstract class BaseAssetServiceImpl<D extends AssetDTO & Multitenant, E extends AssetEntity & Multitenant, ID>
  extends MultitenantServiceImpl
  implements BaseAssetService<D, ID> {

  @Autowired
  private BaseAssetPersistence<E, ID> baseAssetPersistence;

  @Autowired
  protected AssetPersistence assetPersistence;

  @Autowired(required = false)
  protected ServiceEventBus serviceEventBus;


    @Override
  @Transactional
  public D create (D dto) throws ServiceException
  {
    if (!hasAccess(dto)) {
      throw new ServiceException("Access denied for creating asset");
    }
    
    E entity = toEntity(dto);
    E saved = baseAssetPersistence.save(entity);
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
      throw new ServiceException("Access denied for deleting asset with id = " + id);
    }
    
    baseAssetPersistence.deleteById(id);
    if (deletedDto != null) {
      publishCrudEvent(CrudOperation.DELETED, deletedDto);
    }
  }
  
  @Override
  public List<D> findAll () throws ServiceException
  {
    List<E> entities = baseAssetPersistence.findByOrganizationId(tenantDiscriminator.getOrganizationId());
    return toDtos(entities);
  }

  @Override
  public List<D> findByAssetTypeAndStatus (AssetAssetType assetType, AssetStatus status)
  {
	return toDtos(baseAssetPersistence.findByOrganizationIdAndAssetTypeAndStatus(tenantDiscriminator.getOrganizationId(),assetType, status));
  }


  @Override
  public D get (ID id) throws ServiceException
  {
    Optional<E> optional = baseAssetPersistence.findById(id);

    if (optional.isPresent()) {
      if (!hasAccess(optional.get())) {
		throw new ServiceException("Access denied for asset with id = " + id);
	  }
	}
    return optional.isEmpty() ? null : toDto(optional.get());
  }

  
  @Override
  @Transactional
  public D update (D dto) throws ServiceException
  {
    if (!hasAccess(dto)) {
      throw new ServiceException("Access denied for updating asset with id = " + dto.getId());
    }
    E entity = toEntity(dto);
    E saved = baseAssetPersistence.save(entity);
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
      publishEvent(new EntityCrudEvent<D>(operation, "asset", dto.getId(), dto));
    }
  }

  protected abstract E toEntity (D dto);
  protected abstract List<E> toEntities (List<D> dtos);

  protected abstract D toDto (E entity);
  protected abstract List<D> toDtos (List<E> entities);
}
