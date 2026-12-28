package com.github.hwc2243.cms.config;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class CmsNavigationOptionsTest {
  @Test
  void acceptsHoverAndClickConfiguration() {
    assertEquals("hover", new CmsNavigationOptions("hover").getDropdownTrigger());
    assertEquals("click", new CmsNavigationOptions(" CLICK ").getDropdownTrigger());
  }

  @Test
  void rejectsUnknownBehavior() {
    assertThrows(IllegalArgumentException.class, () -> new CmsNavigationOptions("unknown"));
  }
}
