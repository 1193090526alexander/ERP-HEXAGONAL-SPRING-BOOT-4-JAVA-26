package com.develmer.erp_lite.domain.common;

import java.util.Objects;

/**
 * Base class for entities: identity-based equality.
 *
 * @param <ID> identifier type
 */
public abstract class Entity<ID> {

    public abstract ID getId();

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        ID id = getId();
        return id != null && id.equals(((Entity<?>) o).getId());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getId());
    }
}
