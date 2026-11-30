package edu.yeditepe.comp301.inventory;

public record AvailabilityResponse(Long partId, int requestedQuantity, int availableQuantity, boolean available) {
}