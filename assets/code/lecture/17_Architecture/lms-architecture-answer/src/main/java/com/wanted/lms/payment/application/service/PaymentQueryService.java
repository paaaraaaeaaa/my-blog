package com.wanted.lms.payment.application.service;

import com.wanted.lms.payment.application.usecase.PaymentQueryUseCase;
import com.wanted.lms.payment.application.usecase.PaymentView;
import com.wanted.lms.payment.domain.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class PaymentQueryService implements PaymentQueryUseCase {

    private final PaymentRepository paymentRepository;

    @Override
    public PaymentView findPayment(Long paymentId) {
        return paymentRepository.findById(paymentId)
                .map(PaymentView::from)
                .orElseThrow(() -> new NoSuchElementException("결제가 없습니다. paymentId=" + paymentId));
    }
}
