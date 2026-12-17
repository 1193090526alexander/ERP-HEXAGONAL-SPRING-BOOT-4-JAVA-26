package com.develmer.erp_lite.product;

import com.develmer.erp_lite.domain.product.ProductImage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.net.URISyntaxException;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ProductImage Domain Test")
public class ProductImageTest {

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Image Url Is Null")
    void shouldThrowIllegalArgumentExceptionWhenImageUrlIsNull() {
        final String msgEx = "ProductImage imageUrl must not be null";
        IllegalArgumentException targetEx = assertThrows(IllegalArgumentException.class,
                () -> {
                    ProductImage.of(null);
                });

        assertEquals(msgEx, targetEx.getMessage());
    }

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Image Url Has Invalid Syntax")
    void shouldThrowIllegalArgumentExceptionWhenImageUrlHasInvalidSyntax() {
        final String msgEx = "ProductImage imageUrl must be a valid URL, got: https://cdn.com/my image.png";
        IllegalArgumentException targetEx = assertThrows(IllegalArgumentException.class,
                () -> {
                    ProductImage.of("https://cdn.com/my image.png");
                });

        assertEquals(msgEx, targetEx.getMessage());
        assertInstanceOf(URISyntaxException.class, targetEx.getCause());
    }

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Image Url Is Not Http Or Has No Host")
    void shouldThrowIllegalArgumentExceptionWhenImageUrlIsNotHttpOrHasNoHost() {
        final String msgEx = "ProductImage imageUrl must be a valid http(s) URL, got: ";
        IllegalArgumentException targetExForNoScheme = assertThrows(IllegalArgumentException.class,
                () -> {
                    ProductImage.of("cdn.com/image.png");
                });
        assertEquals(msgEx + "cdn.com/image.png", targetExForNoScheme.getMessage());

        IllegalArgumentException targetExForFtp = assertThrows(IllegalArgumentException.class,
                () -> {
                    ProductImage.of("ftp://cdn.com/image.png");
                });
        assertEquals(msgEx + "ftp://cdn.com/image.png", targetExForFtp.getMessage());

        IllegalArgumentException targetExForNoHost = assertThrows(IllegalArgumentException.class,
                () -> {
                    ProductImage.of("http:///image.png");
                });
        assertEquals(msgEx + "http:///image.png", targetExForNoHost.getMessage());
    }

    @Test
    @DisplayName("should Create Product Image When Url Is Http Or Https")
    void shouldCreateProductImageWhenUrlIsHttpOrHttps() {
        ProductImage target = ProductImage.of("  https://cdn.com/products/teclado.png  ");

        assertEquals("https://cdn.com/products/teclado.png", target.imageUrl());
        assertEquals("https://cdn.com/products/teclado.png", target.getFullUrl());
        assertEquals("http://cdn.com/a.png", ProductImage.of("http://cdn.com/a.png").getFullUrl());
        assertEquals("HTTPS://cdn.com/a.png", ProductImage.of("HTTPS://cdn.com/a.png").getFullUrl());
    }

    @Test
    @DisplayName("should Return File Name And Empty When Url Has No Path")
    void shouldReturnFileNameAndEmptyWhenUrlHasNoPath() {
        assertEquals("teclado.png", ProductImage.of("https://cdn.com/products/teclado.png").getFileName());
        assertEquals("", ProductImage.of("https://cdn.com").getFileName());
    }
}
