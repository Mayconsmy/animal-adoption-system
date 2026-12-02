package br.edu.ufersa.aps.adocao;

import br.edu.ufersa.aps.adocao.domain.entity.*;
import br.edu.ufersa.aps.adocao.domain.enums.PorteAnimal;
import br.edu.ufersa.aps.adocao.domain.exception.RegraNegocioException;
import br.edu.ufersa.aps.adocao.repository.AcompanhamentoRepository;
import br.edu.ufersa.aps.adocao.repository.FuncionarioRepository;
import br.edu.ufersa.aps.adocao.repository.SolicitacaoRepository;
import br.edu.ufersa.aps.adocao.service.AcompanhamentoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AcompanhamentoFotosTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Registra acompanhamento com fotos anexadas e permite resolver o arquivo salvo")
    void deveSalvarAcompanhamentoComFotos() {
        AcompanhamentoRepository acompRepo = mock(AcompanhamentoRepository.class);
        SolicitacaoRepository solRepo = mock(SolicitacaoRepository.class);
        FuncionarioRepository funcRepo = mock(FuncionarioRepository.class);

        Funcionario func = new Funcionario("Carlos", "carlos@ufersa.edu.br", "123456", "F-01", "Vet");
        Adotante adotante = new Adotante("Maria", "maria@email.com", "123456", "111.222.333-96",
                LocalDate.of(1998, 5, 14), "(84) 99911-2233", "Rua A, 10");
        Animal animal = new Animal("Simba", "Gato", "SRD", 2, PorteAnimal.PEQUENO, "Macho", "Dócil");
        SolicitacaoAdocao sol = new SolicitacaoAdocao(adotante, animal);
        sol.aprovar(func);
        sol.concluir();

        when(solRepo.findById(1L)).thenReturn(Optional.of(sol));
        when(funcRepo.findById(1L)).thenReturn(Optional.of(func));
        when(acompRepo.save(any(Acompanhamento.class))).thenAnswer(inv -> inv.getArgument(0));

        AcompanhamentoService service = new AcompanhamentoService(acompRepo, solRepo, funcRepo, tempDir.toString());

        MockMultipartFile foto1 = new MockMultipartFile("fotos", "simba1.jpg", "image/jpeg", new byte[]{1, 2, 3, 4});
        MockMultipartFile foto2 = new MockMultipartFile("fotos", "simba2.png", "image/png", new byte[]{5, 6, 7, 8});

        Acompanhamento salvo = service.registrar(1L, 1L, "Excelente", "Visita OK", List.of(foto1, foto2));

        assertEquals(2, salvo.getFotos().size());
        for (String nome : salvo.getFotos()) {
            Path p = service.resolverCaminhoFoto(nome);
            assertNotNull(p);
            assertTrue(Files.exists(p));
        }

        // Também deve rejeitar arquivos que não são imagem
        MockMultipartFile arquivoInvalido = new MockMultipartFile("fotos", "virus.exe", "application/octet-stream", new byte[]{9, 9});
        assertThrows(RegraNegocioException.class,
                () -> service.registrar(1L, 1L, "Excelente", "Teste", List.of(arquivoInvalido)));

        // E proteger contra path traversal
        assertNull(service.resolverCaminhoFoto("../application.properties"));
    }
}
