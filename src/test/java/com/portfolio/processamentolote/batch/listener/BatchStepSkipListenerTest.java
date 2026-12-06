package com.portfolio.processamentolote.batch.listener;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;

class BatchStepSkipListenerTest {

    private final BatchStepSkipListener listener = new BatchStepSkipListener();

    @Test
    void deveRegistrarSkipEmLeituraProcessamentoEEscritaSemLancar() {
        RuntimeException cause = new RuntimeException("falha simulada");

        assertThatCode(() -> listener.onSkipInRead(cause)).doesNotThrowAnyException();
        assertThatCode(() -> listener.onSkipInProcess("item-process", cause)).doesNotThrowAnyException();
        assertThatCode(() -> listener.onSkipInWrite("item-write", cause)).doesNotThrowAnyException();
    }
}
