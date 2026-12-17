package com.develmer.erp_lite.common;

import com.develmer.erp_lite.domain.common.Entity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Objects;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Entity Domain Test")
public class EntityTest {

    /**
     * Entidad mínima para probar la igualdad por identidad de {@link Entity}.
     */
    private static class TestEntity extends Entity<String> {
        private final String id;
        private final String name;

        TestEntity(String id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String getId() {
            return id;
        }
    }

    /**
     * Otra clase con el mismo id, para comprobar que distintas clases no son iguales.
     */
    private static class OtherEntity extends Entity<String> {
        private final String id;

        OtherEntity(String id) {
            this.id = id;
        }

        @Override
        public String getId() {
            return id;
        }
    }

    @Test
    @DisplayName("should Be Equal When It Is The Same Instance")
    void shouldBeEqualWhenItIsTheSameInstance() {
        TestEntity target = new TestEntity(UUID.randomUUID().toString(), "first");

        assertEquals(target, target);
    }

    @Test
    @DisplayName("should Be Equal When Ids Are Equal Even If Other Fields Are Different")
    void shouldBeEqualWhenIdsAreEqualEvenIfOtherFieldsAreDifferent() {
        final String id = UUID.randomUUID().toString();
        TestEntity target = new TestEntity(id, "first");
        TestEntity other = new TestEntity(id, "second");

        assertEquals(target, other);
        assertEquals(target.hashCode(), other.hashCode());
    }

    @Test
    @DisplayName("should Not Be Equal When Ids Are Different")
    void shouldNotBeEqualWhenIdsAreDifferent() {
        TestEntity target = new TestEntity(UUID.randomUUID().toString(), "first");
        TestEntity other = new TestEntity(UUID.randomUUID().toString(), "first");

        assertNotEquals(target, other);
    }

    @Test
    @DisplayName("should Not Be Equal When Other Is Null")
    void shouldNotBeEqualWhenOtherIsNull() {
        TestEntity target = new TestEntity(UUID.randomUUID().toString(), "first");

        assertFalse(target.equals(null));
    }

    @Test
    @DisplayName("should Not Be Equal When Other Is A Different Class With The Same Id")
    void shouldNotBeEqualWhenOtherIsADifferentClassWithTheSameId() {
        final String id = UUID.randomUUID().toString();
        TestEntity target = new TestEntity(id, "first");
        OtherEntity other = new OtherEntity(id);

        assertNotEquals(target, other);
    }

    @Test
    @DisplayName("should Not Be Equal When Id Is Null")
    void shouldNotBeEqualWhenIdIsNull() {
        TestEntity target = new TestEntity(null, "first");
        TestEntity other = new TestEntity(null, "first");

        assertNotEquals(target, other);
    }

    @Test
    @DisplayName("should Return Hash Code Of Id And Zero When Id Is Null")
    void shouldReturnHashCodeOfIdAndZeroWhenIdIsNull() {
        final String id = UUID.randomUUID().toString();
        TestEntity target = new TestEntity(id, "first");
        TestEntity targetWithoutId = new TestEntity(null, "first");

        assertEquals(Objects.hashCode(id), target.hashCode());
        assertEquals(0, targetWithoutId.hashCode());
    }
}
