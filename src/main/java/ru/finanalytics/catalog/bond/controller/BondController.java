package ru.finanalytics.catalog.bond.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.finanalytics.catalog.bond.dto.BondDetailsResponse;
import ru.finanalytics.catalog.bond.dto.BondListItemResponse;
import ru.finanalytics.catalog.bond.service.BondQueryService;

import java.util.List;

@RestController
@RequestMapping("/api/bonds")
public class BondController {

    private final BondQueryService bondQueryService;

    public BondController(BondQueryService bondQueryService) {
        this.bondQueryService = bondQueryService;
    }

    @GetMapping
    public List<BondListItemResponse> getAllBonds() {
        return bondQueryService.getAllBonds();
    }

    @GetMapping("/{id}")
    public BondDetailsResponse getBondById(@PathVariable Long id) {
        return bondQueryService.getBondById(id);
    }
}