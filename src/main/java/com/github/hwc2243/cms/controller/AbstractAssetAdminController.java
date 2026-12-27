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
import com.github.hwc2243.cms.model.AssetAssetType;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Reusable CMS asset administration workflow for host applications. */
public abstract class AbstractAssetAdminController extends AbstractAdminController {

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

  @GetMapping
  public String list(Model model) throws ServiceException {
    authorization.require(CmsAdminAction.VIEW_ASSETS, null);
    model.addAttribute("assets", assetService.findAll());
    model.addAttribute("adminUrls", adminUrls());
    return "admin/assets";
  }

  @GetMapping("/youtube/new")
  public String newYoutube(Model model) throws ServiceException {
    authorization.require(CmsAdminAction.MANAGE_ASSETS, null);
    AssetDTO asset = new AssetDTO();
    asset.setAssetType(AssetAssetType.YOUTUBE_VIDEO);
    return editor(asset, model);
  }

  @GetMapping("/document/new")
  public String newDocument(Model model) throws ServiceException {
    authorization.require(CmsAdminAction.MANAGE_ASSETS, null);
    AssetDTO asset = new AssetDTO();
    asset.setAssetType(AssetAssetType.DOCUMENT);
    return editor(asset, model);
  }

  @GetMapping("/{assetId}")
  public String edit(@PathVariable("assetId") Long id, Model model) throws ServiceException {
    authorization.require(CmsAdminAction.MANAGE_ASSETS, id);
    return editor(requiredAsset(id), model);
  }

  @PostMapping("/youtube")
  public String createYoutube(
      @RequestParam("name") String name,
      @RequestParam("description") String description,
      @RequestParam("url") String url,
      RedirectAttributes attributes, Model model) throws ServiceException {
    authorization.require(CmsAdminAction.MANAGE_ASSETS, null);
    try {
      cmsAssetService.createYoutubeAsset(name, description, url, getCurrentActor());
    } catch (ServiceException ex) {
      AssetDTO asset = submitted(null, name, description, url, null);
      asset.setAssetType(AssetAssetType.YOUTUBE_VIDEO);
      model.addAttribute("error", ex.getMessage());
      return editor(asset, model);
    }
    attributes.addFlashAttribute("message", "YouTube asset created.");
    return "redirect:" + adminUrls().getAssets();
  }

  @PostMapping("/document")
  public String createDocument(
      @RequestParam("documentId") Long documentId,
      @RequestParam("name") String name,
      @RequestParam("description") String description,
      RedirectAttributes attributes, Model model) throws ServiceException {
    authorization.require(CmsAdminAction.MANAGE_ASSETS, null);
    try {
      cmsAssetService.createDocumentAsset(name, description, documentId, getCurrentActor());
    } catch (ServiceException ex) {
      AssetDTO asset = submitted(null, name, description, null, documentId);
      asset.setAssetType(AssetAssetType.DOCUMENT);
      model.addAttribute("error", ex.getMessage());
      return editor(asset, model);
    }
    attributes.addFlashAttribute("message", "Document asset created.");
    return "redirect:" + adminUrls().getAssets();
  }

  @PostMapping("/{assetId}")
  public String update(@PathVariable("assetId") Long id,
      @RequestParam("name") String name,
      @RequestParam(value = "description", defaultValue = "") String description,
      @RequestParam(value = "url", required = false) String url,
      @RequestParam(value = "documentId", required = false) Long documentId,
      Model model, RedirectAttributes attributes) throws ServiceException {
    authorization.require(CmsAdminAction.MANAGE_ASSETS, id);
    AssetDTO original = requiredAsset(id);
    try {
      cmsAssetService.updateAsset(id, name, description, url, documentId, getCurrentActor());
      attributes.addFlashAttribute("message", "Asset updated.");
      return "redirect:" + adminUrls().getAssets();
    } catch (ServiceException ex) {
      AssetDTO asset = submitted(id, name, description, url, documentId);
      asset.setAssetType(original.getAssetType());
      model.addAttribute("error", ex.getMessage());
      return editor(asset, model);
    }
  }

  @PostMapping("/{assetId}/delete")
  public String delete(@PathVariable("assetId") Long id, RedirectAttributes attributes)
      throws ServiceException {
    authorization.require(CmsAdminAction.MANAGE_ASSETS, id);
    requiredAsset(id);
    try {
      cmsAssetService.deleteAsset(id);
      attributes.addFlashAttribute("message", "CMS asset deleted. The source file has not been deleted.");
    } catch (ServiceException ex) {
      attributes.addFlashAttribute("error", ex.getMessage());
    }
    return "redirect:" + adminUrls().getAssets();
  }

  private AssetDTO requiredAsset(Long id) throws ServiceException {
    AssetDTO asset = assetService.get(id);
    if (asset == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Asset not found");
    return asset;
  }

  private String editor(AssetDTO asset, Model model) throws ServiceException {
    model.addAttribute("asset", asset);
    model.addAttribute("adminUrls", adminUrls());
    if (asset.getAssetType() == AssetAssetType.DOCUMENT) {
      model.addAttribute("documentFiles", documentFiles());
    }
    return "admin/asset-edit";
  }

  private AssetDTO submitted(Long id, String name, String description, String url, Long documentId) {
    AssetDTO asset = new AssetDTO();
    asset.setId(id);
    asset.setName(name);
    asset.setDescription(description);
    asset.setExternalUrl(url);
    asset.setDocumentId(documentId);
    return asset;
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
