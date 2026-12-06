package com.portfolio.processamentolote.web;

import com.portfolio.processamentolote.job.JobTriggerResult;
import com.portfolio.processamentolote.job.JobTriggerService;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.BatchStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BatchJobController.class)
class BatchJobControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private JobTriggerService jobTriggerService;

    @Test
    void deveDispararJobComInputFileInformado() throws Exception {
        when(jobTriggerService.dispararImportacao(eq("classpath:data/clientes-demo.csv")))
                .thenReturn(new JobTriggerResult(10L, BatchStatus.STARTING, "importarClientesJob", "classpath:data/clientes-demo.csv"));

        mockMvc.perform(post("/api/jobs/importar-clientes")
                        .param("inputFile", "classpath:data/clientes-demo.csv")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.jobName").value("importarClientesJob"))
                .andExpect(jsonPath("$.inputFile").value("classpath:data/clientes-demo.csv"));
    }

    @Test
    void deveUsarArquivoPadraoQuandoInputFileNaoInformado() throws Exception {
        when(jobTriggerService.dispararImportacao(eq("classpath:data/clientes.csv")))
                .thenReturn(new JobTriggerResult(11L, BatchStatus.STARTING, "importarClientesJob", "classpath:data/clientes.csv"));

        mockMvc.perform(post("/api/jobs/importar-clientes")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.inputFile").value("classpath:data/clientes.csv"));
    }

    @Test
    void deveRetornarErroInternoQuandoDisparoFalha() throws Exception {
        when(jobTriggerService.dispararImportacao(eq("classpath:data/clientes.csv")))
                .thenThrow(new IllegalStateException("launcher indisponível"));

        mockMvc.perform(post("/api/jobs/importar-clientes")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Falha ao disparar job"))
                .andExpect(jsonPath("$.details").value("launcher indisponível"));
    }
}
