package com.chaipay.service;

import com.chaipay.dto.request.CreatePaymentRequest;
import com.chaipay.dto.request.UpdatePaymentStatusRequest;
import com.chaipay.dto.response.*;
import com.chaipay.entity.Merchant;
import com.chaipay.entity.Payment;
import com.chaipay.enums.PaymentStatus;
import com.chaipay.exception.InvalidPaymentStatusTransitionException;
import com.chaipay.exception.MerchantNotFoundByIdException;
import com.chaipay.exception.PaymentAlreadyExistException;
import com.chaipay.exception.PaymentNotFoundException;
import com.chaipay.repository.MerchantRepository;
import com.chaipay.repository.PaymentRepository;
import com.chaipay.specifications.PaymentSpecification;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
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

        payment.updateStatus(request.status());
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

    public PagedResponse<PaymentResponse> findAllPaymentsofMerchant(
            UUID merchant_id,
            PaymentStatus status,
            String customerMobile,
            Instant from,
            Instant to,
            Pageable pageable){
        if(!merchantRepository.existsById(merchant_id)){
            throw new MerchantNotFoundByIdException("Merchant not found");
        }


//        Page<Payment> payments =
//                paymentRepository.findAllByMerchant_Id(merchant_id, pageable);

        Specification<Payment> spec = PaymentSpecification.hasMerchantId(merchant_id);

        if(status!=null){
            spec=spec.and(PaymentSpecification.hasStatus(status));
        }

        if(customerMobile!=null){
            spec=spec.and(PaymentSpecification.hasCustomerMobile(customerMobile));
        }

        if(from!=null){
            spec=spec.and(PaymentSpecification.createdOnOrAfter(from));
        }

        if(to!=null){
            spec=spec.and(PaymentSpecification.createdOnOrBefore(to));
        }





        long start = System.nanoTime();

        Page<Payment> pagePayment=paymentRepository.findAll(spec, pageable);

        long end = System.nanoTime();

        System.out.println(
                "DB_QUERY_TIME_MS = " +
                        ((end - start) / 1_000_000.0)
        );

        Page<PaymentResponse> paymentResponsepage=pagePayment
                .map(this::toResponse);
        return PagedResponse.from(paymentResponsepage);

    }


    public CursorPagedResponse<PaymentResponse> findAllPaymentsofMerchantCursor(
            UUID merchant_id,
            PaymentStatus status,
            String customerMobile,
            PaymentCursor cursor,
            Instant from,
            Instant to,
            int size
//            Pageable pageable
    ){
        if(!merchantRepository.existsById(merchant_id)){
            throw new MerchantNotFoundByIdException("Merchant not found");
        }


//        Page<Payment> payments =
//                paymentRepository.findAllByMerchant_Id(merchant_id, pageable);

        Specification<Payment> spec = PaymentSpecification.hasMerchantId(merchant_id);

        if(status!=null){
            spec=spec.and(PaymentSpecification.hasStatus(status));
        }

        if(customerMobile!=null){
            spec=spec.and(PaymentSpecification.hasCustomerMobile(customerMobile));
        }

        if(from!=null){
            spec=spec.and(PaymentSpecification.createdOnOrAfter(from));
        }

        if(to!=null){
            spec=spec.and(PaymentSpecification.createdOnOrBefore(to));
        }
        if(cursor != null){
            spec=spec.and(
                    PaymentSpecification.afterCursor(
                            cursor.createdOn(),cursor.id()
                    )
            );
        }

        Sort sort =Sort.by(
                Sort.Order.desc("createdOn"),
                Sort.Order.desc("id")
        );

        List<Payment> payments = paymentRepository.findBy(
                spec,query-> query.sortBy(sort).limit(size+1).all()
        );

        boolean hasNext= payments.size()> size;

        long start = System.nanoTime();

        List<Payment> pageItems = payments.subList(0,Math.min(size,payments.size()));


//        Page<Payment> pagePayment=paymentRepository.findAll(spec, pageable);

        long end = System.nanoTime();

        System.out.println(
                "DB_QUERY_TIME_MS = " +
                        ((end - start) / 1_000_000.0)
        );

        List<PaymentResponse> paymentResponsePage=pageItems.stream()
                .map(this::toResponse).toList();
//        return PagedResponse.from(paymentResponsepage);

        PaymentCursor nextCursor=null;

        if(hasNext && !pageItems.isEmpty()){
            Payment lastpage=pageItems.get(pageItems.size()-1);

            nextCursor= new PaymentCursor(
                    lastpage.getCreatedOn(),lastpage.getId()
            );
        }

        return new CursorPagedResponse<>(
                paymentResponsePage,
                nextCursor,
                hasNext

        );

    }

    public MerchantDashboardResponse getMerchantDashboard(UUID merchantId) {

        ZoneId businessZone = ZoneId.of("Asia/Kolkata");

        LocalDate today = LocalDate.now(businessZone);
        LocalDate firstDayOfMonth = today.withDayOfMonth(1);

        Instant todayStart = today
                .atStartOfDay(businessZone)
                .toInstant();

        Instant tomorrowStart = today
                .plusDays(1)
                .atStartOfDay(businessZone)
                .toInstant();

        Instant monthStart = firstDayOfMonth
                .atStartOfDay(businessZone)
                .toInstant();

        Instant nextMonthStart = firstDayOfMonth
                .plusMonths(1)
                .atStartOfDay(businessZone)
                .toInstant();

        MerchantDashboardProjection projection =
                paymentRepository.getMerchantDashboard(
                        merchantId,
                        todayStart,
                        tomorrowStart,
                        monthStart,
                        nextMonthStart
                );

        if (projection == null) {
            throw new MerchantNotFoundByIdException("Merchant not found");
        }

        PaymentStatusCounts statusCounts = new PaymentStatusCounts(
                projection.getCreatedCount(),
                projection.getPendingCount(),
                projection.getProcessingCount(),
                projection.getSuccessCount(),
                projection.getFailedCount(),
                projection.getCancelledCount(),
                projection.getRefundedCount()
        );

        return new MerchantDashboardResponse(
                projection.getTodayCollection(),
                projection.getMonthlyCollection(),
                statusCounts
        );
    }
}
