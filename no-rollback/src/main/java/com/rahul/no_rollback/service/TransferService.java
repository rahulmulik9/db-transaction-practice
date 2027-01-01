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

    // ===== FIX: rollbackFor =====

    //Scenario: the same transfer, with the same checked exception.
    //Fix: rollbackFor tells Spring to roll back for this exception too.
    //What will happen: the error leaves the method, and Spring rolls back.
    //Result: Priya 50,000, Amit 50,000.
    @Transactional(rollbackFor = PaymentFailedException.class)
    public void transferWithRollbackFor() throws PaymentFailedException {
        Account priya = accountRepository.findByName("Priya");
        priya.setBalance(priya.getBalance() - 10000);
        accountRepository.save(priya);

        failPayment();

        Account amit = accountRepository.findByName("Amit");
        amit.setBalance(amit.getBalance() + 10000);
        accountRepository.save(amit);
    }

}