package com.github.hwc2243.cms.persistence.base;




import com.github.hwc2243.cms.entity.PageComponentEntity;
import com.github.hwc2243.cms.model.PageComponentBlockType;
import com.github.hwc2243.cms.model.PageComponentContentState;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface BasePageComponentPersistence<E extends PageComponentEntity, ID> extends JpaRepository<E, ID>
{
    public List<E> findByOrganizationId(Long organizationId);


    public List<E> findByOrganizationIdAndPageIdAndContentStateAndSortOrder(Long organizationId, Long pageId, PageComponentContentState contentState, Integer sortOrder);


    public List<E> findByOrganizationIdAndContentComponent_Id(Long organizationId, Long contentComponentId);
}
