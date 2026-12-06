package com.portfolio.processamentolote.job;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.launch.JobLauncher;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JobTriggerServiceTest {

    @Mock
    private JobLauncher jobLauncher;

    @Mock
    private Job importarClientesJob;

    @InjectMocks
    private JobTriggerService jobTriggerService;

    @Test
    void deveDispararJobComParametrosDeArquivoETimestamp() throws Exception {
        String inputFile = "classpath:data/clientes-demo.csv";
        JobExecution execution = org.mockito.Mockito.mock(JobExecution.class);
        when(execution.getId()).thenReturn(99L);
        when(execution.getStatus()).thenReturn(BatchStatus.STARTING);
        when(importarClientesJob.getName()).thenReturn("importarClientesJob");
        when(jobLauncher.run(eq(importarClientesJob), any(JobParameters.class))).thenReturn(execution);

        JobTriggerResult result = jobTriggerService.dispararImportacao(inputFile);

        assertThat(result.executionId()).isEqualTo(99L);
        assertThat(result.status()).isEqualTo(BatchStatus.STARTING);
        assertThat(result.jobName()).isEqualTo("importarClientesJob");
        assertThat(result.inputFile()).isEqualTo(inputFile);

        ArgumentCaptor<JobParameters> parametersCaptor = ArgumentCaptor.forClass(JobParameters.class);
        verify(jobLauncher).run(eq(importarClientesJob), parametersCaptor.capture());
        JobParameters parameters = parametersCaptor.getValue();
        assertThat(parameters.getString("inputFile")).isEqualTo(inputFile);
        assertThat(parameters.getLong("triggeredAt")).isNotNull();
    }
}
