package com.ecomiebatch.iebatch;

import com.ecomiebatch.iebatch.entity.Ordine;
import com.ecomiebatch.iebatch.entity.RigaOrdine;
import com.ecomiebatch.iebatch.repository.OrdineRepository;
import com.ecomiebatch.iebatch.repository.RigaOrdineRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.test.JobOperatorTestUtils;
import org.springframework.batch.test.context.SpringBatchTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@SpringBatchTest
@ActiveProfiles("test")
class ExportOrdiniJobTest {


    private static final String data = "2026-12-01";

    private static final Path csv = Path.of("export_test"+data+".csv");

    @Autowired
    private JobOperatorTestUtils jobOperatorTestUtils;

    @Autowired
    private Job exportOrdiniJob;

    @Autowired
    private RigaOrdineRepository rigaOrdineRepository;

    @Autowired
    private OrdineRepository ordineRepository;

    @BeforeEach
    void setUp() throws Exception {
        Files.deleteIfExists(csv);

        rigaOrdineRepository.deleteAll();
        ordineRepository.deleteAll();

        LocalDateTime dataDentro = LocalDate.parse(data).atTime(1, 1);
        LocalDateTime dataFuori = LocalDate.parse(data).minusDays(1).atTime(1, 1);

        Ordine ordineDentroTarget = new Ordine();
        ordineDentroTarget.setCodice("ORD-100");
        ordineDentroTarget.setUtente("utente-1");
        ordineDentroTarget.setStato(1);
        ordineDentroTarget.setImporto(new BigDecimal("50.00"));
        ordineDentroTarget.setIndirizzoSpedizione("asd");
        ordineDentroTarget.setIndirizzoFatturazione("asd");
        ordineDentroTarget.setDataCreazione(dataDentro);


        Ordine ordineFuoriTarget = new Ordine();
        ordineFuoriTarget.setCodice("ORD-101");
        ordineFuoriTarget.setUtente("utente-2");
        ordineFuoriTarget.setStato(1);
        ordineFuoriTarget.setImporto(new BigDecimal("25.00"));
        ordineFuoriTarget.setIndirizzoSpedizione("Via Milano 5");
        ordineFuoriTarget.setIndirizzoFatturazione("Via Milano 5");
        ordineFuoriTarget.setDataCreazione(dataFuori);

        Ordine ordineSalvato = ordineRepository.save(ordineDentroTarget);
        ordineRepository.save(ordineFuoriTarget);

        RigaOrdine riga1 = new RigaOrdine();
        riga1.setOrdineId(ordineSalvato.getId());
        riga1.setProdottoId(10);
        riga1.setRigaCarrelloId(null);
        riga1.setQuantita(2);
        riga1.setPrezzoUnitario(new BigDecimal("15.00"));
        riga1.setPrezzoRiga(new BigDecimal("30.00"));
        riga1.setDataCreazione(dataDentro);

        RigaOrdine riga2 = new RigaOrdine();
        riga2.setOrdineId(ordineSalvato.getId());
        riga2.setProdottoId(25);
        riga2.setRigaCarrelloId(null);
        riga2.setQuantita(1);
        riga2.setPrezzoUnitario(new BigDecimal("20.00"));
        riga2.setPrezzoRiga(new BigDecimal("20.00"));
        riga2.setDataCreazione(dataDentro);

        rigaOrdineRepository.saveAll(List.of(riga1, riga2));

        jobOperatorTestUtils.setJob(exportOrdiniJob);
    }

//    @AfterEach
//    void tearDown() throws Exception {
//        Files.deleteIfExists(csv);
//    }


    @Test
    void exportTest() throws Exception {
        JobParameters parametri = new JobParametersBuilder()
                .addString("targetDate", data)
                .toJobParameters();


        JobExecution esecuzione = jobOperatorTestUtils.startJob(parametri);
        assertEquals(ExitStatus.COMPLETED, esecuzione.getExitStatus());

        List<String> righeFile = Files.readAllLines(csv);
        assertEquals("ORD-100;utente-1;asd;asd;50.00;2026-12-01T01:01;10-2|25-1", righeFile.get(2));
    }
}