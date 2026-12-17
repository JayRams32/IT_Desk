package com.itdesk.controller;

import com.itdesk.model.Asset;
import com.itdesk.model.Asset.AssetStatus;
import com.itdesk.service.AssetService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/assets")
public class AssetController {

    private final AssetService assetService;

    public AssetController(AssetService assetService) {
        this.assetService = assetService;
    }

    @GetMapping
    public String assets(Model model) {
        model.addAttribute("assets", assetService.getAll());
        model.addAttribute("totalAssets", assetService.countAll());
        model.addAttribute("availableAssets",
                assetService.countByStatus(AssetStatus.AVAILABLE));
        model.addAttribute("assignedAssets",
                assetService.countByStatus(AssetStatus.ASSIGNED));
        model.addAttribute("repairAssets",
                assetService.countByStatus(AssetStatus.UNDER_REPAIR));
        model.addAttribute("retiredAssets",
                assetService.countByStatus(AssetStatus.RETIRED));
        return "assets";
    }

    @GetMapping("/new")
    public String newAsset(Model model) {
        model.addAttribute("asset", new Asset());
        model.addAttribute("statuses", AssetStatus.values());
        model.addAttribute("pageTitle", "Register new asset");
        return "asset-form";
    }

    @GetMapping("/{id}/edit")
    public String editAsset(@PathVariable Long id, Model model) {
        model.addAttribute("asset", assetService.getById(id));
        model.addAttribute("statuses", AssetStatus.values());
        model.addAttribute("pageTitle", "Edit asset");
        return "asset-form";
    }

    @PostMapping
    public String createAsset(@ModelAttribute Asset asset,
                              RedirectAttributes redirect) {
        try {
            assetService.save(asset);
            redirect.addFlashAttribute("successMessage",
                    "Asset successfully registered.");
            return "redirect:/assets";
        } catch (IllegalArgumentException exception) {
            redirect.addFlashAttribute("errorMessage", exception.getMessage());
            return "redirect:/assets/new";
        }
    }

    @PostMapping("/{id}")
    public String updateAsset(@PathVariable Long id,
                              @ModelAttribute Asset asset,
                              RedirectAttributes redirect) {
        try {
            asset.setId(id);
            assetService.save(asset);
            redirect.addFlashAttribute("successMessage",
                    "Asset details successfully updated.");
            return "redirect:/assets";
        } catch (IllegalArgumentException exception) {
            redirect.addFlashAttribute("errorMessage", exception.getMessage());
            return "redirect:/assets/" + id + "/edit";
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteAsset(@PathVariable Long id,
                              RedirectAttributes redirect) {
        assetService.delete(id);
        redirect.addFlashAttribute("successMessage",
                "Asset successfully removed.");
        return "redirect:/assets";
    }
}
