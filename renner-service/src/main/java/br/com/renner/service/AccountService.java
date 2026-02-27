package br.com.renner.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.renner.domain.Account;
import br.com.renner.domain.AccountRepository;
import br.com.renner.domain.ClientRepository;
import br.com.renner.infra.exception.ClientNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;

    private final ClientRepository clientRepository;

    @Transactional
    public Account createAccount(final Long clientId) {
        log.atDebug().log("Creating account for client id: {}", clientId);

        final var client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ClientNotFoundException(clientId));

        final var account = new Account(client);

        final var result = accountRepository.save(account);
        log.atDebug().log("Account created with id: {}", result.getId());
        return result;
    }

    @Transactional(readOnly = true)
    public List<Account> getAllAccountsByClient(final Long clientId) {
        log.atDebug().log("Getting accounts for client id: {}", clientId);

        final var client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ClientNotFoundException(clientId));

        final var accounts = accountRepository.findByClient(client);

        log.atDebug().log("Found {} accounts for client id: {}", accounts.size(), clientId);
        return accounts;
    }
}
