package edu.yeditepe.comp301.inventory;

import org.springframework.web.bind.annotation.*;
import jakarta.validation.constraints.Positive;
import org.springframework.validation.annotation.Validated;

import java.util.*;

@RestController
@RequestMapping("/api/parts")
@Validated
public class PartsController {
    private final PartCatalog c;

    public PartsController(PartCatalog c) {
        this.c = c;
    }

    @GetMapping
    public Collection<Part> all() {
        return c.all();
    }

    @GetMapping("/{id}")
    public Part get(@PathVariable Long id) {
        return c.get(id);
    }

    @GetMapping("/{id}/availability")
    public AvailabilityResponse availability(@PathVariable Long id, @RequestParam @Positive int quantity) {
        Part p = c.get(id);
        return new AvailabilityResponse(id, quantity, p.availableQuantity(), p.availableQuantity() >= quantity);
    }
}