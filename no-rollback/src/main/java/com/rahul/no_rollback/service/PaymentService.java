package com.rahul.no_rollback.service;

import com.rahul.no_rollback.dto.TransferResponse;
import com.rahul.no_rollback.entity.Account;
import com.rahul.no_rollback.exception.PaymentFailedException;
import com.rahul.no_rollback.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final AccountRepository accountRepository;
    private final TransferService transferService;

    //Scenario: reset the balances, send the money and read the balances again.
    //What will happen: transfer() is in another bean, so a transaction starts.
    //Result: the error is returned, but the debit stays.
    public TransferResponse createCheckedExceptionProblem() {
        setBalance("Priya", 50000);
        setBalance("Amit", 50000);

        String error = null;
        try {
            transferService.transfer();
        } catch (PaymentFailedException e) {
            error = e.getMessage();
        }

        return new TransferResponse(error, getBalance("Priya"), getBalance("Amit"));
    }

    //Scenario: the same steps as the problem.
    //Fix: call transferWithRollbackFor().
    //What will happen: the transaction is rolled back.
    //Result: the error is returned, and no money moves.
    public TransferResponse fixCheckedExceptionWithRollbackFor() {
        setBalance("Priya", 50000);
        setBalance("Amit", 50000);

        String error = null;
        try {
            transferService.transferWithRollbackFor();
        } catch (PaymentFailedException e) {
            error = e.getMessage();
        }

        return new TransferResponse(error, getBalance("Priya"), getBalance("Amit"));
    }

    private Integer getBalance(String name) {
        return accountRepository.findByName(name).getBalance();
    }

    private void setBalance(String name, Integer balance) {
        Account account = accountRepository.findByName(name);
        account.setBalance(balance);
        accountRepository.save(account);
    }
}