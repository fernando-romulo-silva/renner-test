package br.com.renner.service;

import static br.com.renner.domain.TransactionType.DEPOSIT;
import static br.com.renner.domain.TransactionType.TRANSFER;
import static br.com.renner.domain.TransactionType.WITHDRAWAL;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import br.com.renner.domain.AccountRepository;
import br.com.renner.domain.ClientRepository;
import br.com.renner.domain.Transaction;
import br.com.renner.domain.TransactionRepository;
import br.com.renner.infra.exception.AccountNotFoundException;
import br.com.renner.infra.exception.ClientNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionService {

	private final TransactionRepository transactionRepository;

	private final ClientRepository clientRepository;

	private final AccountRepository accountRepository;

	private final EnventService eventService;

	@Transactional
	public Transaction transfer(
			final Long accountDestinationId,
			final Long accountSourceId,
			final Long clientId,
			final BigDecimal value) {
		log.atDebug().log("Creating transfer transaction for account id: {} with value: {}",
				accountDestinationId, value);

		final var client = clientRepository.findById(clientId)
				.orElseThrow(() -> new ClientNotFoundException(clientId));

		final var accountDestination = accountRepository.findById(accountDestinationId)
				.orElseThrow(() -> new AccountNotFoundException(accountDestinationId));

		final var accountSource = accountRepository.findById(accountSourceId)
				.orElseThrow(() -> new AccountNotFoundException(accountSourceId));

		final var transaction = new Transaction.Builder()
				.with($ -> {
					$.type = TRANSFER;
					$.client = client;
					$.value = value;
					$.accountDestination = accountDestination;
					$.accountSource = accountSource;
				}).build();

		final var result = transactionRepository.save(transaction);
		accountRepository.save(accountDestination);
		accountRepository.save(accountSource);

		eventService.sendEvent("Transfer transaction created with id: " + result.getId());

		log.atDebug().log("Transaction created with id: {}", result.getId());
		return result;
	}

	@Transactional
	public Transaction deposit(
			final Long accountDestinationId,
			final Long clientId,
			final BigDecimal value) {
		log.atDebug().log("Creating deposit transaction for account id: {} with value: {}",
				accountDestinationId,
				value);

		final var client = clientRepository.findById(clientId)
				.orElseThrow(() -> new ClientNotFoundException(clientId));

		final var accountDestination = accountRepository.findById(accountDestinationId)
				.orElseThrow(() -> new AccountNotFoundException(accountDestinationId));

		final var transaction = new Transaction.Builder()
				.with($ -> {
					$.type = DEPOSIT;
					$.client = client;
					$.value = value;
					$.accountDestination = accountDestination;
				}).build();

		final var result = transactionRepository.save(transaction);
		accountRepository.save(accountDestination);

		eventService.sendEvent("Deposit transaction created with id: " + result.getId());

		log.atDebug().log("Deposit transaction created with id: {}", result.getId());
		return result;
	}

	@Transactional
	public Transaction withdraw(
			final Long accountSourceId,
			final Long clientId,
			final BigDecimal value) {
		log.atDebug().log("Creating withdrawal transaction for account id: {} with value: {}", accountSourceId, value);

		final var client = clientRepository.findById(clientId)
				.orElseThrow(() -> new ClientNotFoundException(clientId));

		final var accountSource = accountRepository.findById(accountSourceId)
				.orElseThrow(() -> new AccountNotFoundException(accountSourceId));

		final var transaction = new Transaction.Builder()
				.with($ -> {
					$.type = WITHDRAWAL;
					$.client = client;
					$.value = value;
					$.accountSource = accountSource;
				}).build();

		final var result = transactionRepository.save(transaction);
		accountRepository.save(accountSource);

		eventService.sendEvent("Withdrawal transaction created with id: " + result.getId());

		log.atDebug().log("Withdrawal transaction created with id: {}", result.getId());
		return result;
	}

	@Transactional(readOnly = true)
	public List<Transaction> getAllTransactionsByClient(final Long clientId) {
		log.atDebug().log("Getting all transactions for client id: {}", clientId);

		final var client = clientRepository.findById(clientId)
				.orElseThrow(() -> new ClientNotFoundException(clientId));

		final var transactions = transactionRepository.findByClient(client);

		log.atDebug().log("Found {} transactions for client id: {}", transactions.size(), clientId);
		return transactions;
	}
}
