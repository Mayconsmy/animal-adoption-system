package br.edu.ufersa.aps.adocao;

import br.edu.ufersa.aps.adocao.domain.entity.*;
import br.edu.ufersa.aps.adocao.domain.enums.PerfilUsuario;
import br.edu.ufersa.aps.adocao.domain.enums.PorteAnimal;
import br.edu.ufersa.aps.adocao.domain.exception.RegraNegocioException;
import br.edu.ufersa.aps.adocao.repository.*;
import br.edu.ufersa.aps.adocao.service.AdocaoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdminRemoverAdotanteTest {

    private SolicitacaoRepository solicitacaoRepo;
    private AdotanteRepository adotanteRepo;
    private AnimalRepository animalRepo;
    private FuncionarioRepository funcionarioRepo;
    private AdocaoService adocaoService;

    private Funcionario admin;
    private Funcionario funcComum;
    private Adotante adotante;

    @BeforeEach
    void setUp() {
        solicitacaoRepo = mock(SolicitacaoRepository.class);
        adotanteRepo = mock(AdotanteRepository.class);
        animalRepo = mock(AnimalRepository.class);
        funcionarioRepo = mock(FuncionarioRepository.class);
        adocaoService = new AdocaoService(solicitacaoRepo, adotanteRepo, animalRepo, funcionarioRepo);

        admin = new Funcionario("Ana Admin", "ana@ufersa.edu.br", "123456", "F-01", "Admin", PerfilUsuario.ADMINISTRADOR);
        admin.setId(1L);
        funcComum = new Funcionario("Carlos Func", "carlos@ufersa.edu.br", "123456", "F-02", "Vet", PerfilUsuario.FUNCIONARIO);
        funcComum.setId(2L);
        adotante = new Adotante("Lucas Teste", "lucas@email.com", "123456", "999.888.777-14",
                LocalDate.of(2000, 1, 1), "(84) 99999-0000", "Rua A, 10");
        adotante.setId(10L);
    }

    @Test
    @DisplayName("Apenas ADMINISTRADOR pode remover adotante (bloqueia FUNCIONARIO comum)")
    void funcionarioComumNaoPodeRemoverAdotante() {
        when(funcionarioRepo.findById(2L)).thenReturn(Optional.of(funcComum));

        RegraNegocioException ex = assertThrows(RegraNegocioException.class,
                () -> adocaoService.removerAdotante(2L, 10L));
        assertEquals("RN09", ex.getCodigoRegra());
        verify(adotanteRepo, never()).delete(any());
    }

    @Test
    @DisplayName("ADMINISTRADOR remove adotante sem adoções efetivas com sucesso")
    void adminRemoveAdotanteSemAdocaoEfetiva() {
        when(funcionarioRepo.findById(1L)).thenReturn(Optional.of(admin));
        when(adotanteRepo.findById(10L)).thenReturn(Optional.of(adotante));
        when(solicitacaoRepo.findByAdotanteIdOrderByDataSolicitacaoDesc(10L)).thenReturn(List.of());

        assertDoesNotThrow(() -> adocaoService.removerAdotante(1L, 10L));
        verify(adotanteRepo, times(1)).delete(adotante);
    }

    @Test
    @DisplayName("ADMINISTRADOR não pode remover adotante que possui adoção CONCLUIDA ou APROVADA")
    void adminBloqueadoSeAdotantePossuiAdocaoEfetiva() {
        Animal animal = new Animal("Simba", "Gato", "SRD", 2, PorteAnimal.PEQUENO, "Macho", "Dócil");
        SolicitacaoAdocao solConcluida = new SolicitacaoAdocao(adotante, animal);
        solConcluida.aprovar(admin);
        solConcluida.concluir();

        when(funcionarioRepo.findById(1L)).thenReturn(Optional.of(admin));
        when(adotanteRepo.findById(10L)).thenReturn(Optional.of(adotante));
        when(solicitacaoRepo.findByAdotanteIdOrderByDataSolicitacaoDesc(10L)).thenReturn(List.of(solConcluida));

        RegraNegocioException ex = assertThrows(RegraNegocioException.class,
                () -> adocaoService.removerAdotante(1L, 10L));
        assertEquals("RN09", ex.getCodigoRegra());
        verify(adotanteRepo, never()).delete(any());
    }
}
