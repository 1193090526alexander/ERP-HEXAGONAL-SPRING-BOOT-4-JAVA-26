package com.develmer.erp_lite.domain.repositories;

import com.develmer.erp_lite.domain.catalog.CatalogItem;
import com.develmer.erp_lite.domain.catalog.CatalogType;

import javax.xml.catalog.Catalog;
import java.util.List;
import java.util.Optional;

/**
*Port read-only for catalog
 */
public interface CatalogRepository {

    Optional<Catalog> findByType(CatalogType type);
    List<CatalogItem> findItemsByType(CatalogType type);
    Optional<CatalogItem> findItemByTypeAndCode(String code, CatalogType type);
}
