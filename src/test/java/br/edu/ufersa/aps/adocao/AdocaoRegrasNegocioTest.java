package br.edu.ufersa.aps.adocao;

import br.edu.ufersa.aps.adocao.config.DataSeeder;
import br.edu.ufersa.aps.adocao.controller.AdocaoController;
import br.edu.ufersa.aps.adocao.domain.entity.*;
import br.edu.ufersa.aps.adocao.domain.enums.*;
import br.edu.ufersa.aps.adocao.domain.exception.RegraNegocioException;
import br.edu.ufersa.aps.adocao.repository.*;
import br.edu.ufersa.aps.adocao.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AdocaoRegrasNegocioTest {

    @Autowired
    private AdocaoService adocaoService;

    @Autowired
    private AnimalService animalService;

    @Autowired
    private AcompanhamentoService acompanhamentoService;

    @Autowired
    private AdotanteRepository adotanteRepo;

    @Autowired
    private FuncionarioRepository funcionarioRepo;

    @Autowired
    private AnimalRepository animalRepo;

    @Autowired
    private SolicitacaoRepository solicitacaoRepo;

    @Autowired
    private DataSeeder dataSeeder;

    @Autowired
    private AdocaoController adocaoController;

    private Funcionario funcionario;
    private Adotante adotanteValido1;
    private Adotante adotanteValido2;
    private Animal animalDisponivel;

    @BeforeEach
    void setUp() {
        dataSeeder.resetarEPopular();
        funcionario = funcionarioRepo.findAll().get(0);
        adotanteValido1 = adotanteRepo.findByEmailIgnoreCase("maria@email.com").orElseThrow();
        adotanteValido2 = adotanteRepo.findByEmailIgnoreCase("joao@email.com").orElseThrow();
        animalDisponivel = animalService.cadastrar(
                new Animal("Bidu", "Cachorro", "Schnauzer", 2, PorteAnimal.PEQUENO, "Macho", "Cão para testes")
        );
    }

    @Test
    @DisplayName("CT01 - Solicitar adoção de animal disponível com adotante válido (RF04, RN01, RN04)")
    void ct01_solicitarAdocaoAnimalDisponivel() {
        SolicitacaoAdocao solicitacao = adocaoService.solicitar(adotanteValido1.getId(), animalDisponivel.getId());
        assertNotNull(solicitacao.getId());
        assertEquals(StatusSolicitacao.PENDENTE, solicitacao.getStatus());
    }

    @Test
    @DisplayName("CT02 - Bloquear solicitação de adoção de animal indisponível/adotado (RN01)")
    void ct02_bloquearSolicitacaoAnimalIndisponivel() {
        Animal simbaAdotado = animalRepo.findAll().stream()
                .filter(a -> a.getStatus() == StatusAnimal.ADOTADO)
                .findFirst().orElseThrow();

        RegraNegocioException ex = assertThrows(RegraNegocioException.class,
                () -> adocaoService.solicitar(adotanteValido1.getId(), simbaAdotado.getId()));
        assertEquals("RN01", ex.getCodigoRegra());
    }

    @Test
    @DisplayName("CT03 - Aprovar solicitação: reserva o animal e encerra outras solicitações pendentes (RF05, RN02, RN03)")
    void ct03_aprovarSolicitacaoReservaAnimalEEncerraConcorrentes() {
        SolicitacaoAdocao sol1 = adocaoService.solicitar(adotanteValido1.getId(), animalDisponivel.getId());
        SolicitacaoAdocao sol2 = adocaoService.solicitar(adotanteValido2.getId(), animalDisponivel.getId());

        SolicitacaoAdocao aprovada = adocaoService.aprovar(sol1.getId(), funcionario.getId());
        SolicitacaoAdocao concorrente = solicitacaoRepo.findById(sol2.getId()).orElseThrow();
        Animal animalAtualizado = animalRepo.findById(animalDisponivel.getId()).orElseThrow();

        assertEquals(StatusSolicitacao.APROVADA, aprovada.getStatus());
        assertEquals(StatusAnimal.RESERVADO, animalAtualizado.getStatus());
        assertEquals(StatusSolicitacao.REJEITADA, concorrente.getStatus());
        assertNotNull(concorrente.getJustificativaRejeicao());
    }

    @Test
    @DisplayName("CT04 - Bloquear rejeição sem justificativa (RN05)")
    void ct04_bloquearRejeicaoSemJustificativa() {
        SolicitacaoAdocao sol = adocaoService.solicitar(adotanteValido1.getId(), animalDisponivel.getId());

        RegraNegocioException ex = assertThrows(RegraNegocioException.class,
                () -> adocaoService.rejeitar(sol.getId(), funcionario.getId(), "   "));
        assertEquals("RN05", ex.getCodigoRegra());
    }

    @Test
    @DisplayName("CT05 - Concluir adoção: solicitação passa a CONCLUIDA e animal a ADOTADO (RF06, RN02)")
    void ct05_concluirAdocao() {
        SolicitacaoAdocao sol = adocaoService.solicitar(adotanteValido1.getId(), animalDisponivel.getId());
        adocaoService.aprovar(sol.getId(), funcionario.getId());

        SolicitacaoAdocao concluida = adocaoService.concluir(sol.getId(), funcionario.getId());
        Animal animalAtualizado = animalRepo.findById(animalDisponivel.getId()).orElseThrow();

        assertEquals(StatusSolicitacao.CONCLUIDA, concluida.getStatus());
        assertEquals(StatusAnimal.ADOTADO, animalAtualizado.getStatus());
    }

    @Test
    @DisplayName("CT06 - Bloquear exclusão de animal já adotado (RN07)")
    void ct06_bloquearExclusaoAnimalAdotado() {
        Animal simbaAdotado = animalRepo.findAll().stream()
                .filter(a -> a.getStatus() == StatusAnimal.ADOTADO)
                .findFirst().orElseThrow();

        RegraNegocioException ex = assertThrows(RegraNegocioException.class,
                () -> animalService.removerOuInativar(simbaAdotado.getId()));
        assertEquals("RN07", ex.getCodigoRegra());
    }

    @Test
    @DisplayName("CT07 - Bloquear solicitação de adotante menor de 18 anos ou cadastro incompleto (RN04)")
    void ct07_bloquearAdotanteMenorDe18Anos() {
        Adotante menor = adotanteRepo.findByEmailIgnoreCase("lucas.menor@email.com").orElseThrow();

        RegraNegocioException ex = assertThrows(RegraNegocioException.class,
                () -> adocaoService.solicitar(menor.getId(), animalDisponivel.getId()));
        assertEquals("RN04", ex.getCodigoRegra());
    }

    @Test
    @DisplayName("CT08 - Bloquear 3ª solicitação pendente simultânea do mesmo adotante (RN06)")
    void ct08_bloquearTerceiraSolicitacaoPendenteSimultanea() {
        Animal animal2 = animalService.cadastrar(
                new Animal("Nina", "Gato", "Persa", 1, PorteAnimal.PEQUENO, "Fêmea", "Gata dócil")
        );
        Animal animal3 = animalService.cadastrar(
                new Animal("Rex", "Cachorro", "Pastor", 3, PorteAnimal.GRANDE, "Macho", "Cão guarda")
        );

        adocaoService.solicitar(adotanteValido1.getId(), animalDisponivel.getId());
        adocaoService.solicitar(adotanteValido1.getId(), animal2.getId());

        RegraNegocioException ex = assertThrows(RegraNegocioException.class,
                () -> adocaoService.solicitar(adotanteValido1.getId(), animal3.getId()));
        assertEquals("RN06", ex.getCodigoRegra());
    }

    @Test
    @DisplayName("CT09 - Cancelar solicitação aprovada retorna o animal para DISPONIVEL (RF07, RN02)")
    void ct09_cancelarSolicitacaoAprovadaDisponibilizaAnimal() {
        SolicitacaoAdocao sol = adocaoService.solicitar(adotanteValido1.getId(), animalDisponivel.getId());
        adocaoService.aprovar(sol.getId(), funcionario.getId());

        adocaoService.cancelar(sol.getId(), adotanteValido1.getId());

        SolicitacaoAdocao cancelada = solicitacaoRepo.findById(sol.getId()).orElseThrow();
        Animal animalAtualizado = animalRepo.findById(animalDisponivel.getId()).orElseThrow();
        assertEquals(StatusSolicitacao.CANCELADA, cancelada.getStatus());
        assertEquals(StatusAnimal.DISPONIVEL, animalAtualizado.getStatus());
    }

    @Test
    @DisplayName("CT10 - Registrar acompanhamento pós-adoção apenas em solicitação CONCLUIDA (RF08, RN08)")
    void ct10_registrarAcompanhamentoApenasEmAdocaoConcluida() {
        SolicitacaoAdocao solPendente = adocaoService.solicitar(adotanteValido1.getId(), animalDisponivel.getId());

        // Deve bloquear acompanhamento em solicitação não concluída (RN08)
        RegraNegocioException ex = assertThrows(RegraNegocioException.class,
                () -> acompanhamentoService.registrar(solPendente.getId(), funcionario.getId(), "Saudável", "Teste"));
        assertEquals("RN08", ex.getCodigoRegra());

        // Ao aprovar e concluir, deve permitir o registro
        adocaoService.aprovar(solPendente.getId(), funcionario.getId());
        adocaoService.concluir(solPendente.getId(), funcionario.getId());

        Acompanhamento acomp = acompanhamentoService.registrar(
                solPendente.getId(), funcionario.getId(), "Saudável e adaptado", "Visita de 30 dias OK"
        );
        assertNotNull(acomp.getId());
    }

    @Test
    @DisplayName("CT11 - Gerenciar funcionários: permitir apenas ao perfil ADMINISTRADOR (RF11, RN09)")
    void ct11_gerenciarFuncionariosExclusivoAdministrador() {
        Funcionario admin = funcionarioRepo.findByEmailIgnoreCase("ana.abrigo@ufersa.edu.br").orElseThrow();
        Funcionario funcComum = funcionarioRepo.findByEmailIgnoreCase("carlos.abrigo@ufersa.edu.br").orElseThrow();

        assertTrue(admin.isAdministrador());
        assertFalse(funcComum.isAdministrador());

        // 1. Funcionário comum NÃO pode cadastrar novo funcionário (bloqueio RN09)
        Funcionario tentativaInvalida = new Funcionario(
                "Roberto Auxiliar", "roberto.abrigo@ufersa.edu.br", "123456", "FUNC-2026-99", "Auxiliar", PerfilUsuario.FUNCIONARIO
        );
        RegraNegocioException ex = assertThrows(RegraNegocioException.class,
                () -> adocaoController.cadastrarFuncionario(funcComum.getId(), tentativaInvalida));
        assertEquals("RN09", ex.getCodigoRegra());

        // 2. Administrador consegue cadastrar e remover funcionário sem histórico (RF11 / RN09)
        Funcionario novoFunc = adocaoController.cadastrarFuncionario(
                admin.getId(),
                new Funcionario("Mariana Triagem", "mariana.abrigo@ufersa.edu.br", "123456", "FUNC-2026-03", "Analista de Adoção", PerfilUsuario.FUNCIONARIO)
        );
        assertNotNull(novoFunc.getId());
        assertEquals(PerfilUsuario.FUNCIONARIO, novoFunc.getPerfil());

        adocaoController.removerFuncionario(admin.getId(), novoFunc.getId());
        assertTrue(funcionarioRepo.findById(novoFunc.getId()).isEmpty());
    }
}
