package com.develmer.erp_lite.domain.catalog;

import com.develmer.erp_lite.domain.common.AggregateRoot;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Getter
@ToString
@EqualsAndHashCode(callSuper = false)
public class Catalog extends AggregateRoot<String> {

    private final String id;
    private final CatalogType catalogType;
    private final String name;
    private final String description;
    private final List<CatalogItem> items;
    private final boolean isActive;

    public Catalog(
            String id,
            CatalogType catalogType,
            String name,
            String description,
            List<CatalogItem> items,
            boolean isActive) {

        if (catalogType == null) {
            throw new IllegalArgumentException("catalogType cannot be null");
        }
        this.id = id;
        this.catalogType = catalogType;
        this.name = name;
        this.description = description;
        this.items = items != null ? List.copyOf(items) : List.of();
        this.isActive = isActive;
    }

    public Optional<CatalogItem> findItemByCode(String code) {
        return this.items.stream().filter(item -> item.getCode().equals(code)).findFirst();
    }

    public boolean containsItem(String code) {
        return this.findItemByCode(code).isPresent();
    }

    public List<CatalogItem> findItemsActive() {
        return this.items.stream().filter(CatalogItem::isActive).toList();
    }

    public List<CatalogItem> findAllItems() {
        return Collections.unmodifiableList(items);
    }

}
