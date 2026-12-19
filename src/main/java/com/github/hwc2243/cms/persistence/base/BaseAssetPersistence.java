package com.github.hwc2243.cms.persistence.base;




import com.github.hwc2243.cms.entity.AssetEntity;
import com.github.hwc2243.cms.model.AssetAssetType;
import com.github.hwc2243.cms.model.AssetStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface BaseAssetPersistence<E extends AssetEntity, ID> extends JpaRepository<E, ID>
{
    public List<E> findByOrganizationId(Long organizationId);


    public List<E> findByOrganizationIdAndAssetTypeAndStatus(Long organizationId, AssetAssetType assetType, AssetStatus status);


}
