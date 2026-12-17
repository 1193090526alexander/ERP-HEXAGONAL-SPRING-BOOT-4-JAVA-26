package com.develmer.erp_lite.domain.catalog;

import com.develmer.erp_lite.domain.common.Entity;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.util.Map;

@Getter
@ToString
@EqualsAndHashCode(callSuper = false)
public class CatalogItem extends Entity<String> {

    private final String id;
    private final String code;
    private final String value;
    private final String description;
    private final int displayOrder;
    private final Map<String, Object> metadata;
    private boolean isActive;

    public CatalogItem(
            String id,
            String code,
            String value,
            String description,
            int displayOrder,
            Map<String, Object> metadata)
    {
        if (code == null || code.isEmpty()) {
            throw new IllegalArgumentException("code cannot be null or empty");
        }


        this.id = id;
        this.code = code;
        this.value = value;
        this.description = description;
        this.displayOrder = displayOrder;
        this.metadata = metadata != null ? Map.copyOf(metadata) : Map.of();
        this.isActive = true;
    }

    public void turnOffStatus() {
        this.isActive = false;
    }
    public void turnOnStatus() {
        this.isActive = true;
    }

    public Object getMetadata(String key) {
        return this.metadata.get(key);

    }
    public boolean hasMetadata(String key) {
        return this.metadata.containsKey(key);
    }
}
