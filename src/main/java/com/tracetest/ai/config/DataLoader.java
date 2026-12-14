package com.tracetest.ai.config;

import com.tracetest.ai.service.AuthService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Startup runner that invokes explicit, environment-controlled privileged account bootstrapping.
 * Does NOT insert sample test cases, test executions, or bugs into the database.
 */
@Component
public class DataLoader implements CommandLineRunner {

    private final AuthService authService;

    public DataLoader(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public void run(String... args) {
        authService.bootstrapAccounts();
    }
}
