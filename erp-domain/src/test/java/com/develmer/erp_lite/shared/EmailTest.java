package com.develmer.erp_lite.shared;

import com.develmer.erp_lite.domain.shared.Email;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Email Domain Test")
public class EmailTest {

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Value Is Null")
    void shouldThrowIllegalArgumentExceptionWhenValueIsNull() {
        final String msgEx = "Email must not be null";
        IllegalArgumentException targetEx = assertThrows(IllegalArgumentException.class,
                () -> {
                    Email.of(null);
                });

        assertEquals(msgEx, targetEx.getMessage());
    }

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Format Is Invalid")
    void shouldThrowIllegalArgumentExceptionWhenFormatIsInvalid() {
        final String msgEx = "Invalid email address: ana.example.com";
        IllegalArgumentException targetEx = assertThrows(IllegalArgumentException.class,
                () -> {
                    Email.of("ana.example.com");
                });

        assertEquals(msgEx, targetEx.getMessage());
    }

    @Test
    @DisplayName("should Create Email And Strip Spaces When Format Is Valid")
    void shouldCreateEmailAndStripSpacesWhenFormatIsValid() {
        Email target = Email.of("  ana@example.com  ");

        assertEquals("ana@example.com", target.value());
    }
}
