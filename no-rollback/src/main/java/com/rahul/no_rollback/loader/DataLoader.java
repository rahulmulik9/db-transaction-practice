package com.rahul.no_rollback.loader;

import com.rahul.no_rollback.entity.Account;
import com.rahul.no_rollback.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final AccountRepository accountRepository;

    @Override
    public void run(String... args) {
        if (accountRepository.count() == 0) {
            accountRepository.save(new Account("Priya", 50000));
            accountRepository.save(new Account("Amit", 50000));
        }
    }
}