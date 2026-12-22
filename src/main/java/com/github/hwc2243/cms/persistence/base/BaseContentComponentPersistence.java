package com.github.hwc2243.cms.persistence.base;




import com.github.hwc2243.cms.entity.ContentComponentEntity;
import com.github.hwc2243.cms.model.ContentComponentBlockType;
import com.github.hwc2243.cms.model.ContentComponentStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface BaseContentComponentPersistence<E extends ContentComponentEntity, ID> extends JpaRepository<E, ID>
{
    public List<E> findByOrganizationId(Long organizationId);


    public E findFirstByOrganizationIdAndComponentKey(Long organizationId, String componentKey);


    public List<E> findByOrganizationIdAndStatus(Long organizationId, ContentComponentStatus status);


}
