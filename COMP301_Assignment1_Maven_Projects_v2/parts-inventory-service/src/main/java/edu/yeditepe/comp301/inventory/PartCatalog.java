package edu.yeditepe.comp301.inventory;

import org.springframework.stereotype.Component;

import java.util.*;
import java.math.BigDecimal;

@Component
public class PartCatalog {
    private final Map<Long, Part> data = Map.of(101L, new Part(101L, "Oil Filter", new BigDecimal("250.00"), 20),
            102L, new Part(102L, "Air Filter", new BigDecimal("450.00"), 12), 103L,
            new Part(103L, "Brake Pad Set", new BigDecimal("1200.00"), 8), 104L, new Part(104L,
                    "Spark Plug", new BigDecimal("180.00"), 30), 105L, new Part(105L, "Engine Belt", new BigDecimal("850.00"), 0));

    public Part get(Long id) {
        Part p = data.get(id);
        if (p == null) throw new NoSuchElementException("Part not found: " + id);
        return p;
    }

    public Collection<Part> all() {
        return data.values();
    }
}