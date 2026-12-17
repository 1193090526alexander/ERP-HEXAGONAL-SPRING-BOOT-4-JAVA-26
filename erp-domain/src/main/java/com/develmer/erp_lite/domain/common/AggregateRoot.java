package com.develmer.erp_lite.domain.common;

import java.util.ArrayList;
import java.util.List;

/**
 * Base class for aggregate roots. Collects domain events raised by business
 * operations until they are published and cleared by the application layer.
 *
 * @param <ID> identifier type
 */
public abstract class AggregateRoot<ID> extends Entity<ID> {

    private final transient List<DomainEvent> domainEvents = new ArrayList<>();

    protected void registerEvent(DomainEvent event) {
        if (event == null) {
            throw new IllegalArgumentException("Domain event must not be null");
        }
        domainEvents.add(event);
    }

    public List<DomainEvent> getDomainEvents() {
        return List.copyOf(domainEvents);
    }

    /**
     * Returns the pending events and clears them, so each event is published once.
     */
    public List<DomainEvent> pullDomainEvents() {
        List<DomainEvent> events = List.copyOf(domainEvents);
        domainEvents.clear();
        return events;
    }

    public void clearDomainEvents() {
        domainEvents.clear();
    }
}
