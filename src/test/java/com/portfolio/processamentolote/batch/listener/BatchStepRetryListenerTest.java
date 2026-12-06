package com.portfolio.processamentolote.batch.listener;

import com.portfolio.processamentolote.batch.model.ClienteTransformado;
import com.portfolio.processamentolote.domain.ClienteProcessado;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.retry.RetryCallback;
import org.springframework.retry.RetryContext;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BatchStepRetryListenerTest {

    private final BatchStepRetryListener listener = new BatchStepRetryListener();

    @Mock
    private RetryContext retryContext;

    @Mock
    private RetryCallback<Object, RuntimeException> retryCallback;

    @AfterEach
    void limparEstado() {
        listener.afterProcess(null, null);
    }

    @Test
    void deveLogarRetryUsandoIdentificadorDoItemCorrente() {
        ClienteTransformado item = new ClienteTransformado("Ana", "ANA", "ana@example.com");
        listener.beforeProcess(item);
        when(retryContext.getRetryCount()).thenReturn(2);

        assertThatCode(() -> listener.onError(retryContext, retryCallback, new RuntimeException("timeout")))
                .doesNotThrowAnyException();
    }

    @Test
    void deveLogarRetryComFallbackQuandoItemNaoEstaNoThreadLocal() {
        ClienteTransformado item = new ClienteTransformado("  ", "  ", null);
        when(retryContext.getAttribute("item")).thenReturn(item);
        when(retryContext.getRetryCount()).thenReturn(1);

        assertThatCode(() -> listener.onError(retryContext, retryCallback, new RuntimeException("lock")))
                .doesNotThrowAnyException();
    }

    @Test
    void deveAtualizarIdentificadorEmErroDeProcessamento() {
        ClienteTransformado item = new ClienteTransformado("Bob", "BOB", "bob@example.com");
        listener.onProcessError(item, new IllegalStateException("process fail"));
        when(retryContext.getRetryCount()).thenReturn(1);

        assertThatCode(() -> listener.onError(retryContext, retryCallback, new RuntimeException("retry")))
                .doesNotThrowAnyException();

        listener.afterProcess(item, new ClienteProcessado());
    }

    @Test
    void deveUsarDesconhecidoQuandoNaoHaItem() {
        when(retryContext.getAttribute("item")).thenReturn(null);
        when(retryContext.getRetryCount()).thenReturn(1);

        assertThatCode(() -> listener.onError(retryContext, retryCallback, new RuntimeException("sem item")))
                .doesNotThrowAnyException();
    }
}
