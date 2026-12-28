package com.github.hwc2243.cms.config;

import com.github.hwc2243.cms.entity.PageEntity;
import com.github.hwc2243.cms.controller.CmsAdminAuthorization;
import com.github.hwc2243.cms.controller.PermissiveCmsAdminAuthorization;
import com.github.hwc2243.cms.persistence.PagePersistence;
import com.github.hwc2243.cms.service.DefaultTenantDiscriminator;
import com.github.hwc2243.cms.service.TenantDiscriminator;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Registers the CMS services, entities, and generated repositories for a host
 * Spring Boot application.
 */
@Configuration(proxyBeanMethods = false)
@ComponentScan(basePackages = {
    "com.github.hwc2243.cms.controller",
    "com.github.hwc2243.cms.service",
    "com.github.hwc2243.documentlibrary.service"
})
@EntityScan(basePackageClasses = PageEntity.class)
@EnableJpaRepositories(basePackageClasses = PagePersistence.class)
public class CmsConfiguration {

  @Bean
  @ConditionalOnMissingBean(CmsNavigationOptions.class)
  CmsNavigationOptions cmsNavigationOptions(
      @org.springframework.beans.factory.annotation.Value("${cms.navigation.dropdown-trigger:hover}") String trigger) {
    return new CmsNavigationOptions(trigger);
  }

  @Bean
  @ConditionalOnMissingBean(CmsAdminAuthorization.class)
  CmsAdminAuthorization cmsAdminAuthorization() {
    return new PermissiveCmsAdminAuthorization();
  }

  @Bean
  @ConditionalOnMissingBean(TenantDiscriminator.class)
  TenantDiscriminator defaultTenantDiscriminator() {
    return new DefaultTenantDiscriminator();
  }
}
