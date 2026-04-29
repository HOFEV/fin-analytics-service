package ru.finanalytics.analytics.bond.controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import ru.finanalytics.analytics.bond.dto.BondCalculationRequest;
import ru.finanalytics.analytics.bond.dto.BondCalculationResponse;
import ru.finanalytics.analytics.bond.service.BondCalculationService;

@RestController
@RequestMapping("/api/bonds")
public class BondCalculationController {

    private final BondCalculationService bondCalculationService;

    public BondCalculationController(BondCalculationService bondCalculationService) {
        this.bondCalculationService = bondCalculationService;
    }

    @PostMapping("/{id}/calculate")
    public BondCalculationResponse calculate(
            @PathVariable Long id,
            @Valid @RequestBody BondCalculationRequest request
    ) {
        return bondCalculationService.calculate(id, request);
    }
}