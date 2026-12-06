package com.portfolio.processamentolote.batch.processor;

import com.portfolio.processamentolote.batch.model.ClienteTransformado;
import com.portfolio.processamentolote.batch.model.ClienteValidado;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ClienteTransformacaoProcessorTest {

    private final ClienteTransformacaoProcessor processor = new ClienteTransformacaoProcessor();

    @Test
    void deveNormalizarNomeParaMaiusculoEEmailParaMinusculo() {
        ClienteTransformado result = processor.process(new ClienteValidado("João da Silva", "Joao.Silva@Example.COM"));

        assertThat(result.nomeOriginal()).isEqualTo("João da Silva");
        assertThat(result.nomeNormalizado()).isEqualTo("JOÃO DA SILVA");
        assertThat(result.email()).isEqualTo("joao.silva@example.com");
    }
}
