package edu.yeditepe.comp301.vehicle.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

@Component
public class PartsInventoryClient {

    private final RestClient client;

    public PartsInventoryClient(RestClient.Builder b, @Value("${parts.inventory.base-url}") String url) {
        this.client = b.baseUrl(url).build();
    }

    public PartResponse getPart(Long id) {
        try {
            return client.get()
                    .uri("/api/parts/{id}", id)
                    .retrieve()
                    .onStatus(status -> status == HttpStatus.NOT_FOUND, (request, response) -> {
                        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Part not found: " + id);
                    })
                    .onStatus(HttpStatusCode::isError, (request, response) -> {
                        throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Parts Inventory Service error");
                    })
                    .body(PartResponse.class);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Parts Inventory Service is unavailable", e);
        }
    }

    public AvailabilityResponse checkAvailability(Long id, int quantity) {
        try {
            return client.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/parts/{id}/availability")
                            .queryParam("quantity", quantity)
                            .build(id))
                    .retrieve()
                    .onStatus(status -> status == HttpStatus.NOT_FOUND, (request, response) -> {
                        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Part not found: " + id);
                    })
                    .onStatus(HttpStatusCode::isError, (request, response) -> {
                        throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Parts Inventory Service error");
                    })
                    .body(AvailabilityResponse.class);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Parts Inventory Service is unavailable", e);
        }
    }

    public record PartResponse(Long id, String partName, BigDecimal unitPrice, int availableQuantity) {}

    public record AvailabilityResponse(Long partId, int requestedQuantity, int availableQuantity, boolean available) {}
}