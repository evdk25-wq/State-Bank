package com.statebank.infrastructure.adapter.in.web;

import com.statebank.application.port.out.ClientRepository;
import com.statebank.domain.model.Account;
import com.statebank.domain.model.Client;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BankingApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ClientRepository clientRepository;

    @Test
    void shouldSeedHundredClientsAtStartupAndExposeViaApi() throws Exception {
        mockMvc.perform(get("/api/clients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(100)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].accounts").isNotEmpty());
    }

    @Test
    void shouldExecuteTransferAndReturnStructuredErrorsOnFailure() throws Exception {
        List<Client> clients = clientRepository.findAll();
        assertThat(clients).hasSizeGreaterThanOrEqualTo(2);

        Account source = clients.get(0).getAccounts().get(0);
        Account target = clients.get(1).getAccounts().get(0);

        String transferJson = String.format(
                "{\"sourceIban\":\"%s\",\"targetIban\":\"%s\",\"amount\":10.00}",
                source.getIban(), target.getIban()
        );

        mockMvc.perform(post("/api/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transferJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("TRANSFER"))
                .andExpect(jsonPath("$.amount").value(10.00));

        String overdraftJson = String.format(
                "{\"sourceIban\":\"%s\",\"targetIban\":\"%s\",\"amount\":99999999.00}",
                source.getIban(), target.getIban()
        );

        mockMvc.perform(post("/api/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(overdraftJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("INSUFFICIENT_FUNDS"));
    }

    @Test
    void shouldReturn404WhenAccountDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/accounts/FR7600000000000000000000000"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("ACCOUNT_NOT_FOUND"));
    }

    @Test
    void shouldAuthenticateClientAndServeStaticPages() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get("/login.html"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/dashboard.html"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"iban\":\"1\",\"password\":\"secret123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clientId").value(1))
                .andExpect(jsonPath("$.demoOtpHint").value("123456"));
    }
}
