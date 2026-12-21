package com.github.hwc2243.cms.example;

import com.github.hwc2243.cms.controller.AbstractAssetAdminController;
import com.github.hwc2243.cms.controller.CmsAdminAuthorization;
import com.github.hwc2243.cms.service.AssetService;
import com.github.hwc2243.cms.service.CmsAssetService;
import com.github.hwc2243.documentlibrary.dto.DocumentFileDTO;
import com.github.hwc2243.documentlibrary.dto.DocumentFolderDTO;
import com.github.hwc2243.documentlibrary.dto.DocumentLibraryDTO;
import com.github.hwc2243.documentlibrary.service.DocumentFileService;
import com.github.hwc2243.documentlibrary.service.DocumentFolderService;
import com.github.hwc2243.documentlibrary.service.DocumentLibraryService;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/** Demonstration asset library; production hosts must secure this route. */
@Controller
@RequestMapping("/admin/assets")
public class AssetAdminController extends AbstractAssetAdminController {

  public AssetAdminController(
      AssetService assetService,
      CmsAssetService cmsAssetService,
      DocumentFileService documentFileService,
      DocumentFolderService documentFolderService,
      DocumentLibraryService documentLibraryService,
      CmsAdminAuthorization authorization) {
    super(assetService, cmsAssetService, documentFileService, documentFolderService,
        documentLibraryService, authorization);
  }

  @Override
  public String getCurrentActor() {
    return "demo-actor";
  }
}
