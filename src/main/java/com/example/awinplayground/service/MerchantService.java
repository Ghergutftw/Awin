package com.example.awinplayground.service;

import com.example.awinplayground.dto.MerchantResponse;
import com.example.awinplayground.exception.MerchantNotFoundException;
import com.example.awinplayground.repository.MerchantRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MerchantService {

    private final MerchantRepository merchantRepository;

    public List<MerchantResponse> findAll() {
        return merchantRepository.findAll(Sort.by("id")).stream()
                .map(merchant -> new MerchantResponse(merchant.getId(), merchant.getName()))
                .toList();
    }

    public void ensureExists(Long merchantId) {
        if (!merchantRepository.existsById(merchantId)) {
            throw new MerchantNotFoundException(merchantId);
        }
    }
}
