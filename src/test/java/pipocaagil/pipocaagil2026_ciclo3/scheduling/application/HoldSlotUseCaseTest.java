
package pipocaagil.pipocaagil2026_ciclo3.scheduling.application;

import org.junit.jupiter.api.Test;
import pipocaagil.pipocaagil2026_ciclo3.scheduling.domain.Agenda;
import pipocaagil.pipocaagil2026_ciclo3.scheduling.domain.AgendaRepository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class HoldSlotUseCaseTest {

    @Test
    void deveReservarHorarioQuandoEstaDisponivel() {
        AgendaRepository repository = mock(AgendaRepository.class);

        Long slotId = 4L;
        UUID patientId = UUID.randomUUID();
        Instant expiresAt = Instant.now().plusSeconds(60);

        when(repository.hold(slotId, patientId, Agenda.HOLD_DURATION))
                .thenReturn(Optional.of(expiresAt));

        HoldSlotUseCase useCase = new HoldSlotUseCase(repository);

        Instant resultado = useCase.execute(slotId, patientId);

        assertEquals(expiresAt, resultado);

        verify(repository).hold(slotId, patientId, Agenda.HOLD_DURATION);
    }

    @Test
    void deveRejeitarReservaQuandoHorarioEstaIndisponivel() {
        AgendaRepository repository = mock(AgendaRepository.class);

        Long slotId = 4L;
        UUID patientId = UUID.randomUUID();

        when(repository.hold(slotId, patientId, Agenda.HOLD_DURATION))
                .thenReturn(Optional.empty());

        HoldSlotUseCase useCase = new HoldSlotUseCase(repository);

        org.junit.jupiter.api.Assertions.assertThrows(
                pipocaagil.pipocaagil2026_ciclo3.exception.SlotUnavailableException.class,
                () -> useCase.execute(slotId, patientId)
        );

        verify(repository).hold(slotId, patientId, Agenda.HOLD_DURATION);
    }
}
