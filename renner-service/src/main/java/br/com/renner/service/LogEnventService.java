package br.com.renner.service;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class LogEnventService implements EnventService {

    @Override
    public void sendEvent(final String event) {
        log.atInfo().log("Event received: {}", event);
    }
}
