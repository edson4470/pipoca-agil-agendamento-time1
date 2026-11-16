
package pipocaagil.pipocaagil2026_ciclo3.scheduling.application;

import org.junit.jupiter.api.Test;
import pipocaagil.pipocaagil2026_ciclo3.scheduling.domain.AgendaRepository;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.*;

class ConfirmUseCaseTest {

    @Test
    void deveConfirmarAgendamentoQuandoReservaEstaValida() {
        // Simula o reposit├│rio sem alterar o banco de dados
        AgendaRepository repository = mock(AgendaRepository.class);

        Long slotId = 3L;
        UUID patientId = UUID.randomUUID();

        // Simula uma confirma├º├úo bem-sucedida
        when(repository.confirm(slotId, patientId)).thenReturn(true);

        ConfirmUseCase useCase = new ConfirmUseCase(repository);

        // Verifica que a confirma├º├úo n├úo gera erro
        assertDoesNotThrow(() -> useCase.execute(slotId, patientId));

        // Verifica que o reposit├│rio foi chamado corretamente
        verify(repository).confirm(slotId, patientId);
    }

    @Test
    void deveRejeitarConfirmacaoQuandoReservaNaoEstaValida() {
        AgendaRepository repository = mock(AgendaRepository.class);

        Long slotId = 3L;
        UUID patientId = UUID.randomUUID();

        when(repository.confirm(slotId, patientId)).thenReturn(false);

        ConfirmUseCase useCase = new ConfirmUseCase(repository);

        org.junit.jupiter.api.Assertions.assertThrows(
            pipocaagil.pipocaagil2026_ciclo3.exception.HoldExpiredException.class,
            () -> useCase.execute(slotId, patientId)
        );

        verify(repository).confirm(slotId, patientId);
    }
}
