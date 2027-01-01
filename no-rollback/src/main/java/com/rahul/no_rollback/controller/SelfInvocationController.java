package com.rahul.no_rollback.controller;

import com.rahul.no_rollback.dto.TransferResponse;
import com.rahul.no_rollback.service.SelfInvocationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/self-invocation")
@RequiredArgsConstructor
public class SelfInvocationController {

    private final SelfInvocationService selfInvocationService;

    // URL: http://localhost:8080/self-invocation/problem
    // Reply: {"error":"App failed after the debit","priyaBalance":40000,"amitBalance":50000}
    @GetMapping("/problem")
    public TransferResponse problem() {
        return selfInvocationService.createSelfInvocationProblem();
    }

    // URL: http://localhost:8080/self-invocation/fix/separate-bean
    // Reply: {"error":"App failed after the debit","priyaBalance":50000,"amitBalance":50000}
    @GetMapping("/fix/separate-bean")
    public TransferResponse fixWithSeparateBean() {
        return selfInvocationService.fixSelfInvocationWithSeparateBean();
    }
}