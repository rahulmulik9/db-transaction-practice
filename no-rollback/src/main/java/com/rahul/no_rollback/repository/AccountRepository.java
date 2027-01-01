package com.rahul.no_rollback.repository;

import com.rahul.no_rollback.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, Long> {

    Account findByName(String name);
}