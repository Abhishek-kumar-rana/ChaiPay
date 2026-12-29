package com.chaipay.controller;


import com.chaipay.dto.request.CreatePaymentRequest;
import com.chaipay.dto.request.UpdatePaymentStatusRequest;
import com.chaipay.dto.response.PaymentResponse;
import com.chaipay.entity.Payment;
import com.chaipay.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/payments")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<?> savePayment(@RequestBody CreatePaymentRequest createPaymentRequest){
        PaymentResponse response = paymentService.savePayment(createPaymentRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);

    }

    @PostMapping("/{id}/status")
    public ResponseEntity<?> updateStatusPayment(@PathVariable UUID id, @RequestBody UpdatePaymentStatusRequest request){
        PaymentResponse payment=paymentService.updatePaymentStatus(id,request);
        return ResponseEntity.ok(payment);
    }


}
