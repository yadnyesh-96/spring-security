package com.authsystem.backend.service;

import com.authsystem.backend.dto.GeoLocationResponse;
import com.authsystem.backend.exception.CountryDetectionException;
import com.authsystem.backend.exception.RestrictedCountryException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CountryValidationService {

    private final RestClient restClient;

    private final Set<String> restrictedCountries;

    private final boolean localTestEnabled;

    private final String localTestCountry;

    public CountryValidationService(

            @Value("${app.geo.base-url}")
            String baseUrl,

            @Value("${app.geo.restrcted-countries}")
            String restrictedCountries,

            @Value("${app.geo.local-test-enabled}")
            boolean localTestEnabled,

            @Value("${app.geo.local-test-country}")
            String localTestCountry) {

        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();

        JdkClientHttpRequestFactory requestFactory =
                new JdkClientHttpRequestFactory(httpClient);

        requestFactory.setReadTimeout(Duration.ofSeconds(5));

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();

        this.restrictedCountries =
                Arrays.stream(restrictedCountries.split(","))
                        .map(String::trim)
                        .map(code -> code.toUpperCase(Locale.ROOT))
                        .collect(Collectors.toUnmodifiableSet());

        this.localTestEnabled = localTestEnabled;

        this.localTestCountry =
                localTestCountry.trim().toUpperCase(Locale.ROOT);
    }

    public void validateCountry(String ipAddress) {

        String countryCode = detectCountry(ipAddress);

        if (restrictedCountries.contains(countryCode)) {

            throw new RestrictedCountryException(
                    "Registration is not allowed from country: "
                            + countryCode
            );
        }
    }

    private String detectCountry(String ipAddress) {

        if (isLoopbackAddress(ipAddress)) {

            if (localTestEnabled) {
                return localTestCountry;
            }

            throw new CountryDetectionException(
                    "Unable to determine country from localhost"
            );
        }

        GeoLocationResponse response;

        try {

            response = restClient.get()
                    .uri("/{ip}", ipAddress)
                    .retrieve()
                    .body(GeoLocationResponse.class);

        } catch (RestClientException ex) {

            throw new CountryDetectionException(
                    "Country detection service is unavailable"
            );
        }

        if (response == null
                || !response.success()
                || response.countryCode() == null
                || !response.countryCode().matches("[A-Za-z]{2}")) {

            throw new CountryDetectionException(
                    "Unable to determine user's country"
            );
        }

        return response.countryCode()
                .toUpperCase(Locale.ROOT);
    }

    private boolean isLoopbackAddress(String ipAddress) {

        try {

            return InetAddress.getByName(ipAddress)
                    .isLoopbackAddress();

        } catch (UnknownHostException ex) {

            throw new CountryDetectionException(
                    "Invalid client IP address"
            );
        }
    }
}