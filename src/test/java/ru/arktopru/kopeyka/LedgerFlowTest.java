package ru.arktopru.kopeyka;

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
import static org.assertj.core.api.Assertions.assertThatException;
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

    /**
     * Общий хелпер: создаёт RUB-счёт через HTTP и возвращает его id.
     * Заодно это самый частый «зелёный путь» — если он сломается,
     * упадут все тесты, которые его вызывают.
     */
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

    /** Главный сценарий: баланс — производная от журнала.
     * Кладём +1500.00 и списываем 42.00 (в копейках), ожидаем 145800.
     * Таблицы «баланс» в схеме нет — эндпоинт считает sum() по проводкам,
     * поэтому расхождение «баланс vs журнал» невозможно в принципе.
     */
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

    /**
     * Проводка «на ноль» — мусор в журнале: она ничего не меняет, но попадает
     * во все свёрки и отчёты. Сервис отбивает её быстрым 400
     * (ZeroAmountException), CHECK `amount <> 0` в БД — второй эшелон обороны.
     */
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

    /**
     * Чужого счёта не существует — отвечаем 404, а не пустым балансом.
     * Пустой баланс («0») клиент читался бы как «счёт есть, денег нет»,
     * это другой факт, выдумывать его нельзя.
     */
    @Test
    void unknownAccountIsNotFound() throws Exception {
        mvc.perform(get("/api/accounts/" + UUID.randomUUID() + "/balance"))
                .andExpect(status().isNotFound());
    }

    /**
     * Валюта — строго три латинские буквы (ISO 4217). Валидация на входе
     * (Jakarta @Pattern в DTO), CHECK в схеме — второй эшелон на случай
     * записи мимо API. Кириллица в код валюты не пройдёт.
     */
    @Test
    void currencyIsValidatedOnCreate() throws Exception {
        mvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"currency": "рубли", "title": "Невалидный"}
                                """))
                .andExpect(status().isBadRequest());
    }

    /**
     * Сам по себе зелёный контекст — уже проверка: при старте Flyway накатил
     * V1__init.sql, а Hibernate в режиме `ddl-auto: validate` сверил сущности
     * с реальной схемой и промолчал. Плюс фиксируем, что контейнер жив.
     */
    @Test
    void containerHasFlywayMigration() {
        assertThat(POSTGRES.isRunning()).isTrue();
    }

    @Test
    void redTest() {
        assertThat(false).isTrue();
    }
}
