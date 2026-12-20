package com.example.url_shortener.util;

import com.example.url_shortener.exception.InvalidUrlException;

import java.net.URI;
import java.net.URISyntaxException;

public final class UrlValidator {

    private UrlValidator(){}

    public static void validate(String url) {
        if(url == null || url.isBlank()){
            throw new InvalidUrlException("Url must not be empty");
        }

        try{
            URI uri = new URI(url);

            String scheme = uri.getScheme();

            if(!"https".equalsIgnoreCase(scheme) && !"http".equalsIgnoreCase(scheme)){
                throw new InvalidUrlException("Only HTTP and HTTPS urls are supported");
            }

            if (uri.getHost() == null) {

                throw new InvalidUrlException(
                        "URL must contain a valid host"
                );
            }

            if (uri.getUserInfo() != null) {

                throw new InvalidUrlException(
                        "URL must not contain user credentials"
                );
            }

        } catch (URISyntaxException e) {
            throw new InvalidUrlException("Invalid URL format");
        }
    }
}
