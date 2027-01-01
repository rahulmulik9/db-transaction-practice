package com.rahul.no_rollback.service;

import com.rahul.no_rollback.dto.TransferResponse;
import com.rahul.no_rollback.entity.Account;
import com.rahul.no_rollback.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final AccountTransferService accountTransferService;

    private Integer getBalance(String name) {
        return accountRepository.findByName(name).getBalance();
    }

    private void setBalance(String name, Integer balance) {
        Account account = accountRepository.findByName(name);
        account.setBalance(balance);
        accountRepository.save(account);
    }


    // ===== PROBLEM: @Transactional is called from the same class =====

    //Scenario: Priya sends 10,000 to Amit. The app fails in the middle.
    //What will happen: this.transfer() does not go through Spring, so no transaction starts.
    //Result: Priya 40,000, Amit 50,000. 10,000 is lost.
    public TransferResponse createSelfInvocationProblem() {
        setBalance("Priya", 50000);
        setBalance("Amit", 50000);

        String error = null;
        try {
            this.transfer();
        } catch (RuntimeException e) {
            error = e.getMessage();
        }

        return new TransferResponse(error, getBalance("Priya"), getBalance("Amit"));
    }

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
    // ===== FIX: move the transaction to another bean =====

    //Scenario: Priya sends 10,000 to Amit. The app fails in the middle.
    //Fix: call transfer() on another bean, not on this.
    //What will happen: the call goes through the proxy, so a transaction starts.
    //Result: Priya 50,000, Amit 50,000. All rolled back.
    public TransferResponse fixSelfInvocationWithSeparateBean() {
        setBalance("Priya", 50000);
        setBalance("Amit", 50000);

        String error = null;
        try {
            accountTransferService.transfer();
        } catch (RuntimeException e) {
            error = e.getMessage();
        }

        return new TransferResponse(error, getBalance("Priya"), getBalance("Amit"));
    }

}