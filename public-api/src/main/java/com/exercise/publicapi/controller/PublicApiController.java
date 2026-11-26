package com.exercise.publicapi.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.HttpHeaders;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Validated
@RestController
@RequestMapping("/public-api")

public class PublicApiController {
    private final RestTemplate restTemplate;
    private final String userUrl;
    private final String listingUrl;

    public PublicApiController(
            RestTemplate restTemplate,
            @Value("${services.user.url}") String userUrl,
            @Value("${services.listing.url}") String listingUrl
    ) {
        this.restTemplate = restTemplate;
        this.userUrl = userUrl;
        this.listingUrl = listingUrl;
    }

    public record CreateUserRequest(
            @NotBlank @Size(max = 255) String name
    ) {
    }

    public record CreateListingRequest(
            @NotNull @Min(1) Integer userId,
            @NotBlank @Pattern(regexp = "rent|sale") String listingType,
            @NotNull @Min(1) Integer price
    ) {
    }

    @PostMapping("/users")
    public Map<String, Object> createUser(
            @Valid @RequestBody CreateUserRequest request
    ) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();

        form.add("name", request.name());

        JsonNode response = postForm(
                userUrl + "/users", form
        );

        return Map.of("user", response.get("user"));
    }

    @PostMapping("/listings")
    public Map<String, Object> createListing(
            @Valid @RequestBody CreateListingRequest request
    ) {
        getUser(request.userId());

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();

        form.add("userId", request.userId().toString());
        form.add("listingType", request.listingType());
        form.add("price", request.price().toString());

        JsonNode response = postForm(
                listingUrl + "/listings", form
        );

        return Map.of("listing", response.get("listing"));
    }

    @GetMapping("/listings")
    public Map<String, Object> getListings(
            @RequestParam(defaultValue = "1")
            @Min(1) int pageNum,

            @RequestParam(defaultValue = "10")
            @Min(1) int pageSize,

            @RequestParam(required = false)
            @Min(1) Integer userId
    ) {
        UriComponentsBuilder builder =
                UriComponentsBuilder.fromHttpUrl(listingUrl + "/listings")
                        .queryParam("pageNum", pageNum)
                        .queryParam("pageSize", pageSize);
        if (userId != null) {
            builder.queryParam("userId", userId);
        }

        JsonNode response = restTemplate.getForObject(
                builder.build().toUri(),
                JsonNode.class
        );

        List<JsonNode> listings = new ArrayList<>();
        Map<Integer, JsonNode> userCache = new HashMap<>();

        for (JsonNode listing : response.get("listings")) {
            int id = listing.get("userId").asInt();

            JsonNode user = userCache.computeIfAbsent(
                    id, this::getUser
            );

            ObjectNode enriched = (ObjectNode) listing.deepCopy();
            enriched.remove("userId");
            enriched.set("user", user);

            listings.add(enriched);
        }

        return Map.of(
                "result", true,
                "listings", listings
        );
    }

    private JsonNode getUser(Integer id) {
        JsonNode response = restTemplate.getForObject(
                userUrl + "/users/" + id,
                JsonNode.class
        );

        return response.get("user");
    }

    private JsonNode postForm(
            String url,
            MultiValueMap<String, String> form
    ) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(
                MediaType.APPLICATION_FORM_URLENCODED
        );

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(form, headers);

        return restTemplate.postForObject(
                url, request, JsonNode.class
        );
    }
}