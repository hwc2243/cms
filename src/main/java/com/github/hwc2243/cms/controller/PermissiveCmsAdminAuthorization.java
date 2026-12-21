package com.github.hwc2243.cms.controller;

/** Permissive policy used by the standalone demo, which has no security layer. */
public class PermissiveCmsAdminAuthorization implements CmsAdminAuthorization {

  @Override
  public void require(CmsAdminAction action, Long resourceId) {
    // The standalone example intentionally allows all CMS administration actions.
  }
}
