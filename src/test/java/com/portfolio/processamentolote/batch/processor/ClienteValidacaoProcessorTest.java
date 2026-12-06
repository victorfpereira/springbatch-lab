package com.portfolio.processamentolote.batch.processor;

import com.portfolio.processamentolote.batch.model.ClienteValidado;
import com.portfolio.processamentolote.batch.model.CsvRecord;
import jakarta.validation.ValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ClienteValidacaoProcessorTest {

    private final ClienteValidacaoProcessor processor = new ClienteValidacaoProcessor();

    @Test
    void deveValidarETrimarCampos() {
        ClienteValidado result = processor.process(new CsvRecord("  Ana Silva  ", "  ana@example.com  "));

        assertThat(result.nome()).isEqualTo("Ana Silva");
        assertThat(result.email()).isEqualTo("ana@example.com");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void deveRejeitarNomeVazio(String nome) {
        assertThatThrownBy(() -> processor.process(new CsvRecord(nome, "ok@example.com")))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Nome vazio");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void deveRejeitarEmailVazio(String email) {
        assertThatThrownBy(() -> processor.process(new CsvRecord("Ana", email)))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("E-mail vazio");
    }
}
