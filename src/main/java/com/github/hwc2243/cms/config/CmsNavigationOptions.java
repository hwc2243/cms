package com.github.hwc2243.cms.config;

import java.util.Locale;

/** Host configuration for the default navigation interaction. */
public class CmsNavigationOptions {
  private final String dropdownTrigger;

  public CmsNavigationOptions(String dropdownTrigger) {
    this.dropdownTrigger = dropdownTrigger.trim().toLowerCase(Locale.ROOT);
    if (!this.dropdownTrigger.equals("hover") && !this.dropdownTrigger.equals("click")) {
      throw new IllegalArgumentException("cms.navigation.dropdown-trigger must be hover or click");
    }
  }

  public String getDropdownTrigger() { return dropdownTrigger; }
}
