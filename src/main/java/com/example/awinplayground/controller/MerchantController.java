package com.example.awinplayground.controller;

import com.example.awinplayground.dto.MerchantResponse;
import com.example.awinplayground.service.MerchantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/merchants")
@RequiredArgsConstructor
@Tag(name = "Merchants", description = "Merchant selector in the dashboard header")
public class MerchantController {

    private final MerchantService merchantService;

    @GetMapping
    @Operation(summary = "List all merchants")
    public List<MerchantResponse> listMerchants() {
        return merchantService.findAll();
    }
}
