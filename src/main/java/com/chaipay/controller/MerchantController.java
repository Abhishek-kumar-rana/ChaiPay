package com.chaipay.controller;


import com.chaipay.dto.request.CreateMerchantRequest;
import com.chaipay.dto.response.MerchantResponse;
import com.chaipay.service.MerchantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/merchants")
@RequiredArgsConstructor
public class MerchantController {

    private final MerchantService merchantService;

    @PostMapping
    public ResponseEntity<MerchantResponse> createMerchant(@Valid @RequestBody CreateMerchantRequest request){
        MerchantResponse merchantResponse = merchantService.createMerchant(request);
//        return ResponseEntity.ok().body(merchantResponse);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(merchantResponse);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MerchantResponse> getMerchantById(
            @PathVariable UUID id
    ) {
        MerchantResponse response = merchantService.getMerchantById(id);

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<MerchantResponse>> getAllMerchants() {

        List<MerchantResponse> response =
                merchantService.getAllMerchants();

        return ResponseEntity.ok(response);
    }
}
