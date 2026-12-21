package com.github.hwc2243.cms.controller;

import com.github.hwc2243.cms.dto.AssetDTO;
import com.github.hwc2243.cms.service.AssetService;
import com.github.hwc2243.cms.service.CmsAssetService;
import com.github.hwc2243.cms.service.ServiceException;
import com.github.hwc2243.documentlibrary.dto.DocumentFileDTO;
import com.github.hwc2243.documentlibrary.dto.DocumentFolderDTO;
import com.github.hwc2243.documentlibrary.dto.DocumentLibraryDTO;
import com.github.hwc2243.documentlibrary.service.DocumentFileService;
import com.github.hwc2243.documentlibrary.service.DocumentFolderService;
import com.github.hwc2243.documentlibrary.service.DocumentLibraryService;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Reusable CMS asset administration workflow for host applications. */
public abstract class AbstractAssetAdminController {

  private final AssetService assetService;
  private final CmsAssetService cmsAssetService;
  private final DocumentFileService documentFileService;
  private final DocumentFolderService documentFolderService;
  private final DocumentLibraryService documentLibraryService;
  private final CmsAdminAuthorization authorization;

  protected AbstractAssetAdminController(
      AssetService assetService,
      CmsAssetService cmsAssetService,
      DocumentFileService documentFileService,
      DocumentFolderService documentFolderService,
      DocumentLibraryService documentLibraryService,
      CmsAdminAuthorization authorization) {
    this.assetService = assetService;
    this.cmsAssetService = cmsAssetService;
    this.documentFileService = documentFileService;
    this.documentFolderService = documentFolderService;
    this.documentLibraryService = documentLibraryService;
    this.authorization = authorization;
  }

  public abstract String getCurrentActor();

  protected String getAdminPagesPath() {
    return "/admin/pages";
  }

  protected String getAdminAssetsPath() {
    return "/admin/assets";
  }

  protected String getSiteHomePath() {
    return "/";
  }

  protected CmsAdminUrls adminUrls() {
    return new CmsAdminUrls(getAdminPagesPath(), getAdminAssetsPath(), getSiteHomePath());
  }

  @GetMapping
  public String list(Model model) throws ServiceException {
    authorization.require(CmsAdminAction.VIEW_ASSETS, null);
    model.addAttribute("assets", assetService.findAll());
    model.addAttribute("documentFiles", documentFiles());
    model.addAttribute("adminUrls", adminUrls());
    return "admin/assets";
  }

  @PostMapping("/youtube")
  public String createYoutube(
      @RequestParam("name") String name,
      @RequestParam("description") String description,
      @RequestParam("url") String url,
      RedirectAttributes attributes) throws ServiceException {
    authorization.require(CmsAdminAction.MANAGE_ASSETS, null);
    cmsAssetService.createYoutubeAsset(name, description, url, getCurrentActor());
    attributes.addFlashAttribute("message", "YouTube asset created.");
    return "redirect:" + adminUrls().getAssets();
  }

  @PostMapping("/document")
  public String createDocument(
      @RequestParam("documentId") Long documentId,
      @RequestParam("name") String name,
      @RequestParam("description") String description,
      RedirectAttributes attributes) throws ServiceException {
    authorization.require(CmsAdminAction.MANAGE_ASSETS, documentId);
    cmsAssetService.createDocumentAsset(name, description, documentId, getCurrentActor());
    attributes.addFlashAttribute("message", "Document asset created.");
    return "redirect:" + adminUrls().getAssets();
  }

  private List<DocumentFileDTO> documentFiles() throws ServiceException {
    List<DocumentFileDTO> files = new ArrayList<>();
    try {
      for (DocumentLibraryDTO library : documentLibraryService.findAll()) {
        for (DocumentFolderDTO folder : documentFolderService.findFolders(library, null)) {
          collectFiles(folder, files);
        }
      }
    } catch (com.github.hwc2243.documentlibrary.service.ServiceException ex) {
      throw new ServiceException("Unable to load Document Library files", ex);
    }
    return files.stream()
        .sorted(Comparator.comparing(DocumentFileDTO::getName,
            Comparator.nullsLast(Comparator.naturalOrder())))
        .toList();
  }

  private void collectFiles(DocumentFolderDTO folder, List<DocumentFileDTO> files)
      throws com.github.hwc2243.documentlibrary.service.ServiceException {
    files.addAll(documentFileService.findFiles(folder));
    for (DocumentFolderDTO child : documentFolderService.findFolders(null, folder)) {
      collectFiles(child, files);
    }
  }
}
