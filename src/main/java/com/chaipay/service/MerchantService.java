package com.chaipay.service;

import com.chaipay.dto.request.CreateMerchantRequest;
import com.chaipay.dto.response.MerchantResponse;
import com.chaipay.entity.Merchant;
import com.chaipay.enums.MerchantStatus;
import com.chaipay.exception.MerchantAlreadyExistsException;
import com.chaipay.exception.MerchantNotFoundByIdException;
import com.chaipay.repository.MerchantRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class MerchantService {

    private final MerchantRepository merchantRepository;

    @Transactional
    public MerchantResponse createMerchant(CreateMerchantRequest request) {

        if (merchantRepository.existsByMobile(request.mobile())) {
            throw new MerchantAlreadyExistsException(
                    "Merchant with this mobile number already exists"
            );
        }

        Merchant merchant = new Merchant(
                request.name(),
                request.mobile(), request.city(),
                MerchantStatus.ACTIVE
        );

        Merchant savedMerchant = merchantRepository.save(merchant);

        return new MerchantResponse(
                savedMerchant.getId(),
                savedMerchant.getName(),
                savedMerchant.getMobile(),
                savedMerchant.getCity(),
                savedMerchant.getStatus(),
                savedMerchant.getCreated_on()
        );
    }

    @Transactional
    public MerchantResponse getMerchantById(UUID id) {

        Merchant merchant = merchantRepository.findById(id)
                .orElseThrow(() -> new MerchantNotFoundByIdException(
                        "Merchant not found with id: " + id
                ));

        return new MerchantResponse(
                merchant.getId(),
                merchant.getName(),
                merchant.getMobile(),
                merchant.getCity(),
                merchant.getStatus(),
                merchant.getCreated_on()
        );


    }

    @Transactional
    public List<MerchantResponse> getAllMerchants() {

        return merchantRepository.findAll()
                .stream()
                .map(merchant -> new MerchantResponse(
                        merchant.getId(),
                        merchant.getName(),
                        merchant.getMobile(),
                        merchant.getCity(),
                        merchant.getStatus(),
                        merchant.getCreated_on()
                ))
                .toList();
    }

}
