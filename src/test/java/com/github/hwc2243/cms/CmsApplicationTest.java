package com.github.hwc2243.cms;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import com.github.hwc2243.cms.service.TenantDiscriminator;

@SpringBootTest
@AutoConfigureMockMvc
class CmsApplicationTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private TenantDiscriminator tenantDiscriminator;

  @Test
  void standaloneApplicationUsesTheDefaultTenant() {
    org.junit.jupiter.api.Assertions.assertEquals(0L, tenantDiscriminator.getOrganizationId());
  }

  @Test
  void standaloneApplicationRendersPublishedMarkdownPage() throws Exception {
    mockMvc.perform(get("/"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("CMS Example")))
        .andExpect(content().string(containsString("This page is rendered from")))
        .andExpect(content().string(containsString("<strong>Markdown</strong>")))
        .andExpect(content().string(containsString("27 Basic Movements")))
        .andExpect(content().string(containsString("youtube-nocookie.com/embed/sXRoZ8epfzA")));
  }

  @Test
  void adminPageListRendersThePageEditorEntryPoint() throws Exception {
    mockMvc.perform(get("/admin/pages"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Pages")))
        .andExpect(content().string(containsString("CMS Example")))
        .andExpect(content().string(containsString("New page")));
  }

  @Test
  void adminAssetLibraryListsSeededYoutubeAsset() throws Exception {
    mockMvc.perform(get("/admin/assets"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Assets")))
        .andExpect(content().string(containsString("27 Basic Movements")))
        .andExpect(content().string(containsString("Create YouTube asset")));
  }
}
