package com.github.hwc2243.cms.service;

/** Single-tenant discriminator for the standalone CMS demo. */
public class DefaultTenantDiscriminator implements TenantDiscriminator {

  @Override
  public Long getOrganizationId() {
    return 0L;
  }
}
