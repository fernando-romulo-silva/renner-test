package br.com.renner.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.renner.domain.Client;
import br.com.renner.domain.ClientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClientService {

    private final ClientRepository clientRepository;

    @Transactional
    public Client createClient(final String name) {
        log.atDebug().log("Creating client with name: {}", name);

        final var client = new Client(name);
        final var result = clientRepository.save(client);

        log.atDebug().log("Client created with id: {}", result.getId());
        return result;
    }
}
