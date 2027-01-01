package com.rahul.no_rollback.service;

import com.rahul.no_rollback.entity.Account;
import com.rahul.no_rollback.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AccountTransferService {

    private final AccountRepository accountRepository;

    //Scenario: the same transfer as the problem, but in another bean.
    //Fix: the caller uses this bean through the Spring proxy.
    //What will happen: a transaction starts, and the error rolls back the debit.
    //Result: Priya 50,000, Amit 50,000.
    //@Transactional rolls back for RuntimeException and Error, but commits for a checked exception.
    @Transactional
    public void transfer() {
        Account priya = accountRepository.findByName("Priya");
        priya.setBalance(priya.getBalance() - 10000);
        accountRepository.save(priya);

        failHere();

        Account amit = accountRepository.findByName("Amit");
        amit.setBalance(amit.getBalance() + 10000);
        accountRepository.save(amit);
    }

    private void failHere() {
        throw new RuntimeException("App failed after the debit");
    }
}