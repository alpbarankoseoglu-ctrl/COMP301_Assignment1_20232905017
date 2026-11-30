
package edu.yeditepe.comp301.vehicle.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;

@Component
public class PartsInventoryClient {

    private final RestClient client;

    public PartsInventoryClient(
            RestClient.Builder b,
            @Value("${parts.inventory.base-url}") String url) {
        client = b.baseUrl(url).build();
    }

    public PartResponse getPart(Long id) {
        try {
            return client.get()
                    .uri("/api/parts/{id}", id)
                    .retrieve()
                    .body(PartResponse.class);

        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Part not found: " + id);

        } catch (RestClientException e) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Parts Inventory Service unavailable");
        }
    }

    public AvailabilityResponse checkAvailability(
            Long id, int quantity) {
        try {
            return client.get()
                    .uri("/api/parts/{id}/availability?quantity={q}",
                            id, quantity)
                    .retrieve()
                    .body(AvailabilityResponse.class);

        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Part not found: " + id);

        } catch (RestClientException e) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Parts Inventory Service unavailable");
        }
    }

    public record PartResponse(
            Long id,
            String partName,
            BigDecimal unitPrice,
            int availableQuantity) {}

    public record AvailabilityResponse(
            Long partId,
            int requestedQuantity,
            int availableQuantity,
            boolean available) {}
}
