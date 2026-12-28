package com.github.hwc2243.cms.persistence;

import com.github.hwc2243.cms.entity.PageEntity;
import jakarta.persistence.LockModeType;
import java.util.List;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

/** Custom navigation queries kept separate from ServiceBuilder-generated repositories. */
public interface PageNavigationPersistence extends Repository<PageEntity, Long> {
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select p from Page p where p.organizationId = :organizationId order by p.id")
  List<PageEntity> lockNavigationPages(@Param("organizationId") Long organizationId);
}
