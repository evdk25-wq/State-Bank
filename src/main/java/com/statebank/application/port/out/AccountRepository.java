package com.statebank.application.port.out;

import com.statebank.domain.model.Account;

import java.util.List;
import java.util.Optional;

public interface AccountRepository {

    Account save(Account account);

    Optional<Account> findByIban(String iban);

    List<Account> findAll();
}
