package com.develmer.erp_lite.domain.product;

import java.net.URI;
import java.net.URISyntaxException;

/**
 * Product image URL stored in AWS S3. Must be an absolute http(s) URL.
 */
public record ProductImage(String imageUrl) {

    public ProductImage {
        if (imageUrl == null) {
            throw new IllegalArgumentException("ProductImage imageUrl must not be null");
        }
        imageUrl = imageUrl.strip();
        URI uri = parse(imageUrl);
        String scheme = uri.getScheme();
        if (scheme == null
                || !(scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"))
                || uri.getHost() == null) {
            throw new IllegalArgumentException("ProductImage imageUrl must be a valid http(s) URL, got: " + imageUrl);
        }
    }

    public static ProductImage of(String imageUrl) {
        return new ProductImage(imageUrl);
    }

    public String getFullUrl() {
        return imageUrl;
    }

    public String getFileName() {
        String path = parse(imageUrl).getPath();
        if (path == null || path.isEmpty()) {
            return "";
        }
        return path.substring(path.lastIndexOf('/') + 1);
    }

    private static URI parse(String url) {
        try {
            return new URI(url);
        } catch (URISyntaxException e) {
            throw new IllegalArgumentException("ProductImage imageUrl must be a valid URL, got: " + url, e);
        }
    }
}
