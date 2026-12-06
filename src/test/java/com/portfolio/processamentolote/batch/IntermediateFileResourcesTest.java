package com.portfolio.processamentolote.batch;

import org.junit.jupiter.api.Test;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobInstance;
import org.springframework.batch.core.JobParameters;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class IntermediateFileResourcesTest {

    @Test
    void deveCriarDiretorioTemporarioComRecursosIntermediarios() throws Exception {
        JobExecution execution = new JobExecution(new JobInstance(1L, "importarClientesJob"), 7L, new JobParameters());

        IntermediateFileResources resources = new IntermediateFileResources(execution);

        Path validated = resources.validatedResource().getFile().toPath();
        Path transformed = resources.transformedResource().getFile().toPath();

        assertThat(validated.getFileName().toString()).isEqualTo("validated.csv");
        assertThat(transformed.getFileName().toString()).isEqualTo("transformed.csv");
        assertThat(Files.isDirectory(validated.getParent())).isTrue();
        assertThat(validated.getParent().toString()).contains("proclote-batch");
        assertThat(validated.getParent().getFileName().toString()).isEqualTo("7");
    }
}
