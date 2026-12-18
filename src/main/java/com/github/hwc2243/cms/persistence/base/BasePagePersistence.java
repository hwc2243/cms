package com.github.hwc2243.cms.persistence.base;




import com.github.hwc2243.cms.entity.PageEntity;
import com.github.hwc2243.cms.model.PageStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface BasePagePersistence<E extends PageEntity, ID> extends JpaRepository<E, ID>
{


    public E findFirstBySlug(String slug);


    public List<E> findByStatus(PageStatus status);


}
