package com.itdesk.service;

import com.itdesk.model.Asset;
import com.itdesk.model.Asset.AssetStatus;
import com.itdesk.repository.AssetRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AssetService {

    private final AssetRepository repository;

    public AssetService(AssetRepository repository) {
        this.repository = repository;
    }

    public List<Asset> getAll() {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    public Asset getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Asset not found."));
    }

    public long countAll() {
        return repository.count();
    }

    public long countByStatus(AssetStatus status) {
        return repository.countByStatus(status);
    }

    @Transactional
    public void save(Asset asset) {
        if (asset.getAssetTag() == null || asset.getAssetTag().isBlank()
                || asset.getName() == null || asset.getName().isBlank()) {
            throw new IllegalArgumentException("Asset tag and asset name are required.");
        }

        asset.setAssetTag(asset.getAssetTag().trim().toUpperCase());
        asset.setName(asset.getName().trim());

        boolean duplicate = asset.getId() == null
                ? repository.existsByAssetTag(asset.getAssetTag())
                : repository.existsByAssetTagAndIdNot(asset.getAssetTag(), asset.getId());

        if (duplicate) {
            throw new IllegalArgumentException("That asset tag is already registered.");
        }

        if (asset.getStatus() == AssetStatus.ASSIGNED
                && (asset.getAssignedTo() == null || asset.getAssignedTo().isBlank())) {
            throw new IllegalArgumentException("An assigned asset must have an employee name.");
        }

        if (asset.getStatus() != AssetStatus.ASSIGNED) {
            asset.setAssignedTo(null);
        }

        repository.save(asset);
    }

    public void delete(Long id) {
        repository.delete(getById(id));
    }
}
