package com.chaipay.service;

import com.chaipay.dto.request.CreatePaymentRequest;
import com.chaipay.dto.request.UpdatePaymentStatusRequest;
import com.chaipay.dto.response.PaymentResponse;
import com.chaipay.entity.Merchant;
import com.chaipay.entity.Payment;
import com.chaipay.enums.PaymentStatus;
import com.chaipay.exception.InvalidPaymentStatusTransitionException;
import com.chaipay.exception.MerchantNotFoundByIdException;
import com.chaipay.exception.PaymentAlreadyExistException;
import com.chaipay.exception.PaymentNotFoundException;
import com.chaipay.repository.MerchantRepository;
import com.chaipay.repository.PaymentRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {
    private final PaymentRepository paymentRepository;
    private final MerchantRepository merchantRepository;


    @Transactional
    public PaymentResponse savePayment(CreatePaymentRequest request){
        Merchant merchant= merchantRepository.findById(request.merchantId()).orElseThrow(()-> new MerchantNotFoundByIdException("Merchant not found"));
        if(paymentRepository.existsByPaymentRef(request.paymentRef())){
            throw new PaymentAlreadyExistException("Payment already exist with this same reference number");
        }
        Payment payment=new Payment(
                merchant,
                request.paymentRef(),
                request.customerMobile(),
                request.amount(),
                PaymentStatus.PENDING
        );
        Payment savepayment=paymentRepository.save(payment);
        return toResponse(savepayment);
    }

    public PaymentResponse updatePaymentStatus(UUID id, UpdatePaymentStatusRequest request){

        Payment payment=paymentRepository.findById(id).orElseThrow(()->new PaymentNotFoundException("Payment not found with this id"));

        if(payment.getStatus() != PaymentStatus.PENDING) {
            throw new InvalidPaymentStatusTransitionException(
                    "Only PENDING payments can be updated"
            );
        }

        if(request.status() != PaymentStatus.SUCCESS
                && request.status() != PaymentStatus.FAILED) {
            throw new InvalidPaymentStatusTransitionException(
                    "Payment can only transition to SUCCESS or FAILED"
            );
        }

        payment.updateStatus(PaymentStatus.SUCCESS);
        Payment savepayment= paymentRepository.save(payment);
        return toResponse(savepayment);
    }

    private PaymentResponse toResponse(Payment payment) {

        return new PaymentResponse(
                payment.getId(),
                payment.getMerchant().getId(),
                payment.getPaymentRef(),
                payment.getCustomerMobile(),
                payment.getAmount(),
                payment.getStatus(),
                payment.getCreatedOn()
        );
    }
}
