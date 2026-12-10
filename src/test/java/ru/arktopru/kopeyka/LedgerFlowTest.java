package ru.arktopru.kopeyka;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Сквозной прогон на живой Postgres (не in-memory — у нас специфика postgres
 * с uuid/bigint и CHECK-ограничениями). Требует Docker; без Docker тест
 * просто скипается, а не падает.
 */
@Testcontainers(disabledWithoutDocker = true)
@AutoConfigureMockMvc
@SpringBootTest
class LedgerFlowTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    private UUID createAccount() throws Exception {
        String body = mvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"currency": "RUB", "title": "Основной счёт"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.currency").value("RUB"))
                .andReturn().getResponse().getContentAsString();
        return UUID.fromString(json.readTree(body).get("id").asText());
    }

    @Test
    void balanceIsDerivedFromEntries() throws Exception {
        UUID accountId = createAccount();

        mvc.perform(post("/api/accounts/" + accountId + "/entries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount": 150000, "txnId": "deposit-1", "description": "Пополнение"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.amount").value(150000));

        mvc.perform(post("/api/accounts/" + accountId + "/entries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount": -4200, "txnId": "withdraw-1", "description": "Списание"}
                                """))
                .andExpect(status().isCreated());

        mvc.perform(get("/api/accounts/" + accountId + "/balance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(145800));
    }

    @Test
    void zeroAmountEntryIsRejected() throws Exception {
        UUID accountId = createAccount();

        mvc.perform(post("/api/accounts/" + accountId + "/entries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount": 0, "txnId": "noop-1", "description": "Попытка шума"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void unknownAccountIsNotFound() throws Exception {
        mvc.perform(get("/api/accounts/" + UUID.randomUUID() + "/balance"))
                .andExpect(status().isNotFound());
    }

    @Test
    void currencyIsValidatedOnCreate() throws Exception {
        mvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"currency": "рубли", "title": "Невалидный"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void containerHasFlywayMigration() {
        // Flyway должен накатить V1 при старте контекста; если бы легаси-таблиц не было,
        // контекст бы не поднялся (ddl-auto: validate). Проверяем заодно, что БД живая.
        assertThat(POSTGRES.isRunning()).isTrue();
    }
}
