package com.github.hwc2243.cms.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/** Returned when a host-provided CMS admin policy rejects an operation. */
@ResponseStatus(HttpStatus.FORBIDDEN)
public class CmsAdminAccessDeniedException extends RuntimeException {

  public CmsAdminAccessDeniedException(CmsAdminAction action, Long resourceId) {
    super("Not authorized for CMS action " + action
        + (resourceId == null ? "" : " on resource " + resourceId));
  }
}
