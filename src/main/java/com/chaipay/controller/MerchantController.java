package com.chaipay.controller;


import com.chaipay.api.ApiResponse;
import com.chaipay.dto.request.CreateMerchantRequest;
import com.chaipay.dto.response.*;
import com.chaipay.enums.PaymentStatus;
import com.chaipay.service.MerchantService;
import com.chaipay.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/merchants")
@RequiredArgsConstructor
public class MerchantController {

    private final MerchantService merchantService;

    private final PaymentService paymentService;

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


    @GetMapping("/{merchant_id}/payments")
    public ApiResponse<PagedResponse<PaymentResponse>> getPaymentById(
            @PathVariable UUID merchant_id,
            @RequestParam(required = false) PaymentStatus status,
            @RequestParam(required = false) String customerMobile,
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
           ){
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC,"createdOn")
        );
        PagedResponse<PaymentResponse> merchantPayments= paymentService.findAllPaymentsofMerchant(
                merchant_id,
                status,
                customerMobile,
                from,
                to,
                pageable
        );
        return ApiResponse.ok("Payments fetched succesfully",merchantPayments);
    }

    @GetMapping("/{merchant_id}/payments/cursor")
    public ApiResponse<CursorPagedResponse<PaymentResponse>> getPaymentsByCursor(
            @PathVariable("merchant_id") UUID merchantId,

            @RequestParam(required = false) PaymentStatus status,
            @RequestParam(required = false) String customerMobile,
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to,

            @RequestParam(required = false) Instant cursorCreatedOn,
            @RequestParam(required = false) UUID cursorId,

            @RequestParam(defaultValue = "20") int size
    ) {
        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Size must be between 1 and 100"
            );
        }

        if ((cursorCreatedOn == null) != (cursorId == null)) {
            throw new IllegalArgumentException(
                    "Both cursorCreatedOn and cursorId must be provided together"
            );
        }

        PaymentCursor cursor = null;

        if (cursorCreatedOn != null) {
            cursor = new PaymentCursor(cursorCreatedOn, cursorId);
        }

        CursorPagedResponse<PaymentResponse> payments =
                paymentService.findAllPaymentsofMerchantCursor(
                        merchantId,
                        status,
                        customerMobile,
                        cursor,
                        from,
                        to,
                        size
                );

        return ApiResponse.ok(
                "Payments fetched successfully",
                payments
        );
    }

    @GetMapping("/{merchant_id}/dashboard")
    public ApiResponse<MerchantDashboardResponse> getMerchantDashboard(
            @PathVariable("merchant_id") UUID merchantId
    ) {
        MerchantDashboardResponse dashboard =
                paymentService.getMerchantDashboard(merchantId);

        return ApiResponse.ok(
                "Dashboard fetched successfully",
                dashboard
        );
    }


}