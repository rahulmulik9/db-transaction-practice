package com.rahul.no_rollback.controller;

import com.rahul.no_rollback.dto.TransferResponse;
import com.rahul.no_rollback.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/checked-exception")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    // URL: http://localhost:8080/checked-exception/problem
    // Reply: {"error":"Payment failed after the debit","priyaBalance":40000,"amitBalance":50000}
    @GetMapping("/problem")
    public TransferResponse problem() {
        return paymentService.createCheckedExceptionProblem();
    }

    // URL: http://localhost:8080/checked-exception/fix/rollback-for
    // Reply: {"error":"Payment failed after the debit","priyaBalance":50000,"amitBalance":50000}
    @GetMapping("/fix/rollback-for")
    public TransferResponse fixWithRollbackFor() {
        return paymentService.fixCheckedExceptionWithRollbackFor();
    }
}