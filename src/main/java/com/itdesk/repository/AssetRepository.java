package com.itdesk.repository;

import com.itdesk.model.Asset;
import com.itdesk.model.Asset.AssetStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssetRepository extends JpaRepository<Asset, Long> {
    long countByStatus(AssetStatus status);
    boolean existsByAssetTag(String assetTag);
    boolean existsByAssetTagAndIdNot(String assetTag, Long id);
}
