package com.github.hwc2243.cms.example;

import com.github.hwc2243.cms.dto.AssetDTO;
import com.github.hwc2243.cms.model.AssetStatus;
import com.github.hwc2243.cms.service.AssetService;
import com.github.hwc2243.cms.service.CmsAssetService;
import com.github.hwc2243.cms.service.ServiceException;
import com.github.hwc2243.documentlibrary.dto.DocumentFileDTO;
import com.github.hwc2243.documentlibrary.dto.DocumentFolderDTO;
import com.github.hwc2243.documentlibrary.dto.DocumentLibraryDTO;
import com.github.hwc2243.documentlibrary.service.DocumentFileService;
import com.github.hwc2243.documentlibrary.service.DocumentFolderService;
import com.github.hwc2243.documentlibrary.service.DocumentLibraryService;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Demonstration asset library; production hosts must secure this route. */
@Controller
@RequestMapping("/admin/assets")
public class AssetAdminController {

  private static final String DEMO_ACTOR = "admin-demo";

  private final AssetService assetService;
  private final CmsAssetService cmsAssetService;
  private final DocumentFileService documentFileService;
  private final DocumentFolderService documentFolderService;
  private final DocumentLibraryService documentLibraryService;

  public AssetAdminController(
      AssetService assetService,
      CmsAssetService cmsAssetService,
      DocumentFileService documentFileService,
      DocumentFolderService documentFolderService,
      DocumentLibraryService documentLibraryService) {
    this.assetService = assetService;
    this.cmsAssetService = cmsAssetService;
    this.documentFileService = documentFileService;
    this.documentFolderService = documentFolderService;
    this.documentLibraryService = documentLibraryService;
  }

  @GetMapping
  public String list(Model model) throws ServiceException {
    model.addAttribute("assets", assetService.findAll());
    model.addAttribute("documentFiles", documentFiles());
    return "admin/assets";
  }

  @PostMapping("/youtube")
  public String createYoutube(
      @RequestParam("name") String name,
      @RequestParam("description") String description,
      @RequestParam("url") String url,
      RedirectAttributes attributes) throws ServiceException {
    cmsAssetService.createYoutubeAsset(name, description, url, DEMO_ACTOR);
    attributes.addFlashAttribute("message", "YouTube asset created.");
    return "redirect:/admin/assets";
  }

  @PostMapping("/document")
  public String createDocument(
      @RequestParam("documentId") Long documentId,
      @RequestParam("name") String name,
      @RequestParam("description") String description,
      RedirectAttributes attributes) throws ServiceException {
    cmsAssetService.createDocumentAsset(name, description, documentId, DEMO_ACTOR);
    attributes.addFlashAttribute("message", "Document asset created.");
    return "redirect:/admin/assets";
  }

  private List<DocumentFileDTO> documentFiles() throws ServiceException {
    List<DocumentFileDTO> files = new java.util.ArrayList<>();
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
