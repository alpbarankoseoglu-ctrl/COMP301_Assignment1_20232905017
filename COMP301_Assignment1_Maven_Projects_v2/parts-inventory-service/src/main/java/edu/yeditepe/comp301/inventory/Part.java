package edu.yeditepe.comp301.inventory;

import java.math.BigDecimal;

public record Part(Long id, String partName, BigDecimal unitPrice, int availableQuantity) {
}