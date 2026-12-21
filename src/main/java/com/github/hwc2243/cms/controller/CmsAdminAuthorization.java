package com.github.hwc2243.cms.controller;

/** Host-provided authorization boundary for CMS administration operations. */
public interface CmsAdminAuthorization {

  /**
   * Authorizes an action for an optional page or resource ID.
   *
   * @throws CmsAdminAccessDeniedException when the current actor is not authorized
   */
  void require (CmsAdminAction action, Long resourceId);
}
