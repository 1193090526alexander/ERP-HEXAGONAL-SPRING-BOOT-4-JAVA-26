package com.develmer.erp_lite.common;

import com.develmer.erp_lite.domain.common.AggregateRoot;
import com.develmer.erp_lite.domain.common.DomainEvent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("AggregateRoot Domain Test")
public class AggregateRootTest {

    /**
     * Agregado mínimo que expone registerEvent (protected) para poder probarlo.
     */
    private static class TestAggregate extends AggregateRoot<String> {
        private final String id = UUID.randomUUID().toString();

        @Override
        public String getId() {
            return id;
        }

        void raise(DomainEvent event) {
            registerEvent(event);
        }
    }

    private record TestEvent(Instant timestamp) implements DomainEvent {
    }

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Event Is Null")
    void shouldThrowIllegalArgumentExceptionWhenEventIsNull() {
        final String msgEx = "Domain event must not be null";
        TestAggregate target = new TestAggregate();
        IllegalArgumentException targetEx = assertThrows(IllegalArgumentException.class,
                () -> {
                    target.raise(null);
                });

        assertEquals(msgEx, targetEx.getMessage());
        assertTrue(target.getDomainEvents().isEmpty());
    }

    @Test
    @DisplayName("should Register Events And Return An Unmodifiable Copy")
    void shouldRegisterEventsAndReturnAnUnmodifiableCopy() {
        TestAggregate target = new TestAggregate();
        TestEvent event = new TestEvent(Instant.now());

        target.raise(event);

        assertEquals(List.of(event), target.getDomainEvents());
        assertThrows(UnsupportedOperationException.class,
                () -> {
                    target.getDomainEvents().add(event);
                });
    }

    @Test
    @DisplayName("should Pull Domain Events And Clear Them")
    void shouldPullDomainEventsAndClearThem() {
        TestAggregate target = new TestAggregate();
        TestEvent first = new TestEvent(Instant.now());
        TestEvent second = new TestEvent(Instant.now());
        target.raise(first);
        target.raise(second);

        assertEquals(List.of(first, second), target.pullDomainEvents());
        assertTrue(target.pullDomainEvents().isEmpty());
    }

    @Test
    @DisplayName("should Clear Domain Events")
    void shouldClearDomainEvents() {
        TestAggregate target = new TestAggregate();
        target.raise(new TestEvent(Instant.now()));

        target.clearDomainEvents();

        assertTrue(target.getDomainEvents().isEmpty());
    }
}
