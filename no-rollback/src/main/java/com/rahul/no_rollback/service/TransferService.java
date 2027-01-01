package com.rahul.no_rollback.service;

import com.rahul.no_rollback.entity.Account;
import com.rahul.no_rollback.exception.PaymentFailedException;
import com.rahul.no_rollback.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TransferService {

    private final AccountRepository accountRepository;

    // ===== PROBLEM: a checked exception does not roll back =====

    //Scenario: Priya sends 10,000 to Amit. The payment fails in the middle.
    //What will happen: the transaction starts, but Spring commits it for a checked exception.
    //Result: Priya 40,000, Amit 50,000. 10,000 is lost.
    @Transactional
    public void transfer() throws PaymentFailedException {
        Account priya = accountRepository.findByName("Priya");
        priya.setBalance(priya.getBalance() - 10000);
        accountRepository.save(priya);

        failPayment();

        Account amit = accountRepository.findByName("Amit");
        amit.setBalance(amit.getBalance() + 10000);
        accountRepository.save(amit);
    }

    private void failPayment() throws PaymentFailedException {
        throw new PaymentFailedException("Payment failed after the debit");
    }
}