package com.wanted.event.common.enrollment;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Slf4j
@Service
@RequiredArgsConstructor
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;

    /* 시스템 : 수강 승인하기 -> 수강 승인됨 (수강 UPDATE) */
    @Transactional
    public void approve(Long enrollmentId) {
        enrollmentRepository.findById(enrollmentId).orElseThrow().approve();
        // 어느 트랜잭션 안에서 실행되는지 확인한다.
        log.info("[수강] 수강 승인됨 - enrollmentId={}, 트랜잭션={}",
                enrollmentId, TransactionSynchronizationManager.getCurrentTransactionName());
    }
}
