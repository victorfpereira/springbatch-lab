package com.portfolio.processamentolote.batch.processor;

import com.portfolio.processamentolote.batch.model.ClienteTransformado;
import com.portfolio.processamentolote.domain.ClienteProcessado;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class ClienteCargaProcessorTest {

    private final ClienteCargaProcessor processor = new ClienteCargaProcessor();

    @Test
    void deveMapearClienteTransformadoParaEntidade() {
        OffsetDateTime before = OffsetDateTime.now().minusSeconds(1);

        ClienteProcessado result = processor.process(
                new ClienteTransformado("Maria Costa", "MARIA COSTA", "maria@example.com")
        );

        assertThat(result.getNomeOriginal()).isEqualTo("Maria Costa");
        assertThat(result.getNomeNormalizado()).isEqualTo("MARIA COSTA");
        assertThat(result.getEmail()).isEqualTo("maria@example.com");
        assertThat(result.getProcessadoEm()).isAfter(before);
        assertThat(result.getId()).isNull();
    }
}
