package br.com.renner.controller;

import static org.springframework.http.HttpStatus.CREATED;
import static org.springframework.http.HttpStatus.OK;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import static org.springframework.http.MediaType.TEXT_PLAIN_VALUE;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Description;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.com.renner.dto.DepositPostRequest;
import br.com.renner.dto.TransactionGetByClientResponse;
import br.com.renner.dto.TransferPostRequest;
import br.com.renner.service.TransactionService;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequiredArgsConstructor
@Description("Controller for transaction API")
@RequestMapping(TransactionController.REST_URL)
public class TransactionController {

	public static final String REST_URL = "/transactions";

	private final TransactionService transactionService;

	private final ModelMapper modelMapper;

	@ResponseStatus(OK)
	@GetMapping(value = "/{id:[\\d]*}", produces = APPLICATION_JSON_VALUE)
	public List<TransactionGetByClientResponse> getById(
			@Parameter(description = "The Transaction client id's", example = "1000") //
			@PathVariable(name = "id", required = true) //
			final Long id) {
		log.atDebug().log("Received request to get Transaction for client with ID: {}", id);

		final var transactions = transactionService.getAllTransactionsByClient(id);

		final var result = transactions
				.stream()
				.map(transaction -> modelMapper.map(transaction, TransactionGetByClientResponse.class))
				.collect(Collectors.toList());

		log.atDebug().log("Returning TransactionGetByClientResponse: {}", result);
		return result;
	}

	@ResponseStatus(CREATED)
	@PostMapping(value = "/deposit", consumes = APPLICATION_JSON_VALUE, produces = { APPLICATION_JSON_VALUE })
	public void deposit(
			@Validated @RequestBody final DepositPostRequest request,
			final HttpServletResponse response) {
		log.atDebug().log("Received request to create deposit: {}", request);

		final var result = transactionService.deposit(request.accountId(), request.clientId(), request.value());
		response.addHeader("Location", REST_URL + "/" + result.getId());

		log.atDebug().log("Deposit created with id: {}", result.getId());
	}

	@ResponseStatus(CREATED)
	@PostMapping(value = "/transfer", consumes = APPLICATION_JSON_VALUE, produces = { APPLICATION_JSON_VALUE })
	public void transfer(
			@Validated @RequestBody final TransferPostRequest request,
			final HttpServletResponse response) {
		log.atDebug().log("Received request to create transfer: {}", request);

		final var result = transactionService.transfer(
				request.accountDestinationId(),
				request.accountSourceId(),
				request.clientId(), request.value());

		response.addHeader("Location", REST_URL + "/" + result.getId());

		log.atDebug().log("Transfer created with id: {}", result.getId());
	}
}
