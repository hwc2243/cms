package com.github.hwc2243.cms.controller;

/** Administrative operations that a host application may authorize independently. */
public enum CmsAdminAction {
  VIEW_PAGES,
  REORDER_PAGES,
  CREATE_DRAFT,
  EDIT_DRAFT,
  PREVIEW,
  PUBLISH,
  ARCHIVE,
  VIEW_ASSETS,
  MANAGE_ASSETS,
  VIEW_CONTENT_COMPONENTS,
  MANAGE_CONTENT_COMPONENTS
}
