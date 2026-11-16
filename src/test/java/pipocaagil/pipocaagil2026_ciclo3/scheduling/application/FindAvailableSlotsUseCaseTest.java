
package pipocaagil.pipocaagil2026_ciclo3.scheduling.application;

import org.junit.jupiter.api.Test;
import pipocaagil.pipocaagil2026_ciclo3.scheduling.domain.AgendaRepository;
import pipocaagil.pipocaagil2026_ciclo3.scheduling.domain.AvailableSlot;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class FindAvailableSlotsUseCaseTest {

    @Test
    void deveConsultarHorariosDisponiveis() {
        AgendaRepository repository = mock(AgendaRepository.class);

        String specialty = "GERIATRA";
        LocalDate from = LocalDate.of(2026, 11, 16);
        LocalDate to = LocalDate.of(2026, 11, 16);

        List<AvailableSlot> horarios = List.of();

        when(repository.findAvailable(specialty, from, to))
                .thenReturn(horarios);

        FindAvailableSlotsUseCase useCase =
                new FindAvailableSlotsUseCase(repository);

        List<AvailableSlot> resultado =
                useCase.execute(specialty, from, to);

        assertEquals(horarios, resultado);

        verify(repository).findAvailable(specialty, from, to);
    }

    @Test
    void deveRetornarHorariosQuandoExistemDisponiveis() {
        AgendaRepository repository = mock(AgendaRepository.class);

        String specialty = "GERIATRA";
        LocalDate from = LocalDate.of(2026, 11, 16);
        LocalDate to = LocalDate.of(2026, 11, 16);

        AvailableSlot horario = mock(AvailableSlot.class);
        List<AvailableSlot> horarios = List.of(horario);

        when(repository.findAvailable(specialty, from, to))
                .thenReturn(horarios);

        FindAvailableSlotsUseCase useCase =
                new FindAvailableSlotsUseCase(repository);

        List<AvailableSlot> resultado =
                useCase.execute(specialty, from, to);

        assertEquals(1, resultado.size());
        assertEquals(horario, resultado.get(0));

        verify(repository).findAvailable(specialty, from, to);
    }
}
