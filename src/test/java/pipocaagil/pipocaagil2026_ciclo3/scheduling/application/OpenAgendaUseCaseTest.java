
package pipocaagil.pipocaagil2026_ciclo3.scheduling.application;

import org.junit.jupiter.api.Test;
import pipocaagil.pipocaagil2026_ciclo3.exception.InvalidAgendaException;
import pipocaagil.pipocaagil2026_ciclo3.scheduling.application.request.OpenAgenda;
import pipocaagil.pipocaagil2026_ciclo3.scheduling.domain.AgendaRepository;
import pipocaagil.pipocaagil2026_ciclo3.scheduling.domain.DoctorRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class OpenAgendaUseCaseTest {

    @Test
    void deveRejeitarAgendaComDataFinalAnteriorAInicial() {
        AgendaRepository agendaRepository = mock(AgendaRepository.class);
        DoctorRepository doctorRepository = mock(DoctorRepository.class);

        LocalDate inicio = LocalDate.now().plusDays(10);
        LocalDate fim = inicio.minusDays(1);

        OpenAgenda request = new OpenAgenda(
                "123456",
                null,
                null,
                inicio,
                fim,
                Set.of(),
                List.of(),
                30
        );

        OpenAgendaUseCase useCase =
                new OpenAgendaUseCase(agendaRepository, doctorRepository);

        assertThrows(
                InvalidAgendaException.class,
                () -> useCase.execute(request)
        );

        verifyNoInteractions(agendaRepository, doctorRepository);
    }


    @Test
    void deveRejeitarAgendaComDataNoPassado() {
        AgendaRepository agendaRepository = mock(AgendaRepository.class);
        DoctorRepository doctorRepository = mock(DoctorRepository.class);

        LocalDate inicio = LocalDate.now().minusDays(1);
        LocalDate fim = LocalDate.now().plusDays(5);

        OpenAgenda request = new OpenAgenda(
                "123456",
                null,
                null,
                inicio,
                fim,
                Set.of(),
                List.of(),
                30
        );

        OpenAgendaUseCase useCase =
                new OpenAgendaUseCase(agendaRepository, doctorRepository);

        assertThrows(
                InvalidAgendaException.class,
                () -> useCase.execute(request)
        );

        verifyNoInteractions(agendaRepository, doctorRepository);
    }

    @Test
    void deveRejeitarAgendaComPeriodoSuperiorANoventaDias() {
        AgendaRepository agendaRepository = mock(AgendaRepository.class);
        DoctorRepository doctorRepository = mock(DoctorRepository.class);

        LocalDate inicio = LocalDate.now().plusDays(1);
        LocalDate fim = inicio.plusDays(91);

        OpenAgenda request = new OpenAgenda(
                "123456",
                null,
                null,
                inicio,
                fim,
                Set.of(),
                List.of(),
                30
        );

        OpenAgendaUseCase useCase =
                new OpenAgendaUseCase(agendaRepository, doctorRepository);

        assertThrows(
                InvalidAgendaException.class,
                () -> useCase.execute(request)
        );

        verifyNoInteractions(agendaRepository, doctorRepository);
    }

    @Test
    void deveRejeitarJanelasDeAtendimentoSobrepostas() {
        AgendaRepository agendaRepository = mock(AgendaRepository.class);
        DoctorRepository doctorRepository = mock(DoctorRepository.class);

        LocalDate inicio = LocalDate.now().plusDays(1);
        LocalDate fim = inicio.plusDays(5);

        OpenAgenda request = new OpenAgenda(
                "123456",
                null,
                null,
                inicio,
                fim,
                Set.of(),
                List.of(
                        new pipocaagil.pipocaagil2026_ciclo3.scheduling.application.request.ServiceWindow(
                                java.time.LocalTime.of(8, 0),
                                java.time.LocalTime.of(12, 0)
                        ),
                        new pipocaagil.pipocaagil2026_ciclo3.scheduling.application.request.ServiceWindow(
                                java.time.LocalTime.of(11, 0),
                                java.time.LocalTime.of(14, 0)
                        )
                ),
                30
        );

        OpenAgendaUseCase useCase =
                new OpenAgendaUseCase(agendaRepository, doctorRepository);

        assertThrows(
                InvalidAgendaException.class,
                () -> useCase.execute(request)
        );

        verifyNoInteractions(agendaRepository, doctorRepository);
    }

    @Test
    void deveAbrirAgendaValidaComOitoHorarios() {
        AgendaRepository agendaRepository = mock(AgendaRepository.class);
        DoctorRepository doctorRepository = mock(DoctorRepository.class);

        var medico = new pipocaagil.pipocaagil2026_ciclo3.scheduling.domain.Doctor(
                "Medico Teste",
                "123456",
                pipocaagil.pipocaagil2026_ciclo3.scheduling.domain.UfCrm.AL,
                null
        );

        when(doctorRepository.findByCRMAndUF(
                "123456",
                pipocaagil.pipocaagil2026_ciclo3.scheduling.domain.UfCrm.AL
        )).thenReturn(medico);

        when(agendaRepository.saveIgnoringExisting(anyList()))
                .thenReturn(8);

        LocalDate segunda = LocalDate.now().plusDays(1);

        while (segunda.getDayOfWeek() != java.time.DayOfWeek.MONDAY) {
            segunda = segunda.plusDays(1);
        }

        OpenAgenda request = new OpenAgenda(
                "123456",
                pipocaagil.pipocaagil2026_ciclo3.scheduling.domain.UfCrm.AL,
                pipocaagil.pipocaagil2026_ciclo3.scheduling.domain.CareModality.PRESENCIAL,
                segunda,
                segunda,
                Set.of(
                        pipocaagil.pipocaagil2026_ciclo3.scheduling.application.request.DaysOfWeek.SEG
                ),
                List.of(
                        new pipocaagil.pipocaagil2026_ciclo3.scheduling.application.request.ServiceWindow(
                                java.time.LocalTime.of(8, 0),
                                java.time.LocalTime.of(12, 0)
                        )
                ),
                30
        );

        OpenAgendaUseCase useCase =
                new OpenAgendaUseCase(agendaRepository, doctorRepository);

        var resultado = useCase.execute(request);

        org.junit.jupiter.api.Assertions.assertNotNull(resultado);
        org.junit.jupiter.api.Assertions.assertEquals(8, resultado.totalGenerated());
        org.junit.jupiter.api.Assertions.assertEquals(8, resultado.created());
        org.junit.jupiter.api.Assertions.assertEquals(0, resultado.skipped());

        verify(agendaRepository).saveIgnoringExisting(
                org.mockito.ArgumentMatchers.argThat(
                        slots -> slots.size() == 8
                )
        );
    }

}
