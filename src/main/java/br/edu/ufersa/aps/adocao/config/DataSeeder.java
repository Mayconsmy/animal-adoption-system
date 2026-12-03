package br.edu.ufersa.aps.adocao.config;

import br.edu.ufersa.aps.adocao.domain.entity.*;
import br.edu.ufersa.aps.adocao.domain.enums.PerfilUsuario;
import br.edu.ufersa.aps.adocao.domain.enums.PorteAnimal;
import br.edu.ufersa.aps.adocao.domain.security.SenhaHashUtil;
import br.edu.ufersa.aps.adocao.repository.*;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Component
public class DataSeeder {

    private final AnimalRepository animalRepo;
    private final AdotanteRepository adotanteRepo;
    private final FuncionarioRepository funcionarioRepo;
    private final SolicitacaoRepository solicitacaoRepo;
    private final AcompanhamentoRepository acompRepo;

    public DataSeeder(AnimalRepository animalRepo,
                      AdotanteRepository adotanteRepo,
                      FuncionarioRepository funcionarioRepo,
                      SolicitacaoRepository solicitacaoRepo,
                      AcompanhamentoRepository acompRepo) {
        this.animalRepo = animalRepo;
        this.adotanteRepo = adotanteRepo;
        this.funcionarioRepo = funcionarioRepo;
        this.solicitacaoRepo = solicitacaoRepo;
        this.acompRepo = acompRepo;
    }

    @PostConstruct
    @Transactional
    public void init() {
        if (funcionarioRepo.count() == 0 && animalRepo.count() == 0) {
            popularDadosDemonstracao();
        } else {
            migrarSenhasLegadasParaHash();
        }
    }

    /**
     * Garante que todos os usuários já persistidos no banco local tenham suas senhas
     * convertidas para o formato de hash criptográfico PBKDF2-HMAC-SHA256.
     */
    private void migrarSenhasLegadasParaHash() {
        for (Funcionario fn : funcionarioRepo.findAll()) {
            if (!SenhaHashUtil.estaHasheada(fn.getSenhaHash())) {
                fn.setSenhaHash(fn.getSenhaHash());
                funcionarioRepo.save(fn);
            }
        }
        for (Adotante ad : adotanteRepo.findAll()) {
            if (!SenhaHashUtil.estaHasheada(ad.getSenhaHash())) {
                ad.setSenhaHash(ad.getSenhaHash());
                adotanteRepo.save(ad);
            }
        }
    }

    @Transactional
    public void resetarEPopular() {
        acompRepo.deleteAll();
        acompRepo.flush();
        solicitacaoRepo.deleteAllInBatch();
        animalRepo.deleteAllInBatch();
        adotanteRepo.deleteAll();
        adotanteRepo.flush();
        funcionarioRepo.deleteAll();
        funcionarioRepo.flush();
        popularDadosDemonstracao();
    }

    private void popularDadosDemonstracao() {
        // 1. Funcionários e Administrador do Abrigo
        Funcionario funcAna = funcionarioRepo.save(new Funcionario(
                "Ana Clara Souza",
                "ana.abrigo@ufersa.edu.br",
                "123456",
                "FUNC-2026-01",
                "Coordenadora Geral / Administradora",
                PerfilUsuario.ADMINISTRADOR
        ));
        Funcionario funcCarlos = funcionarioRepo.save(new Funcionario(
                "Carlos Eduardo Lima",
                "carlos.abrigo@ufersa.edu.br",
                "123456",
                "FUNC-2026-02",
                "Médico Veterinário / Acompanhamento",
                PerfilUsuario.FUNCIONARIO
        ));

        // 2. Adotantes (para testar todos os cenários CT01 a CT07)
        Adotante adotanteMaria = adotanteRepo.save(new Adotante(
                "Maria Fernanda Oliveira",
                "maria@email.com",
                "123456",
                "111.222.333-96",
                LocalDate.of(1998, 5, 14),
                "(84) 99911-2233",
                "Rua das Acácias, 120, Nova Betânia, Mossoró-RN"
        ));

        Adotante adotanteJoao = adotanteRepo.save(new Adotante(
                "João Pedro Santos",
                "joao@email.com",
                "123456",
                "555.666.777-20",
                LocalDate.of(1992, 9, 20),
                "(84) 99822-3344",
                "Av. Leste Oeste, 450, Centro, Mossoró-RN"
        ));

        // Adotante menor de 18 anos (para demonstrar bloqueio da RN04 / CT07)
        adotanteRepo.save(new Adotante(
                "Lucas Menor (16 anos - Teste RN04)",
                "lucas.menor@email.com",
                "123456",
                "999.888.777-14",
                LocalDate.now().minusYears(16),
                "(84) 99777-6655",
                "Rua Projetada, 45, Alto de São Manoel, Mossoró-RN"
        ));

        // Adotante com cadastro incompleto (para demonstrar bloqueio da RN04)
        adotanteRepo.save(new Adotante(
                "Beatriz Cadastro Incompleto (Teste RN04)",
                "beatriz.incompleta@email.com",
                "123456",
                "",
                LocalDate.of(2000, 3, 10),
                "",
                ""
        ));

        // 3. Animais em diferentes estados
        Animal thor = animalRepo.save(new Animal(
                "Thor", "Cachorro", "SRD (Vira-lata)", 2,
                PorteAnimal.MEDIO, "Macho",
                "Cão dócil, vacinado, vermifugado e castrado. Ótimo com crianças."
        ));

        Animal luna = animalRepo.save(new Animal(
                "Luna", "Gato", "Siamês Mestiço", 1,
                PorteAnimal.PEQUENO, "Fêmea",
                "Gatinha carinhosa, acostumada com caixa de areia e apartamento."
        ));

        Animal max = animalRepo.save(new Animal(
                "Max", "Cachorro", "Labrador Mestiço", 4,
                PorteAnimal.GRANDE, "Macho",
                "Brincalhão e protetor, ideal para casas com quintal amplo."
        ));

        Animal mel = animalRepo.save(new Animal(
                "Mel", "Cachorro", "Poodle Mestiço", 3,
                PorteAnimal.PEQUENO, "Fêmea",
                "Calma e silenciosa, resgatada há 2 meses e pronta para um lar."
        ));

        Animal simba = animalRepo.save(new Animal(
                "Simba", "Gato", "SRD Laranja", 2,
                PorteAnimal.PEQUENO, "Macho",
                "Muito sociável com outros gatos, castrado e testado FIV/FeLV negativo."
        ));

        // 4. Solicitações de demonstração em diferentes estados (SM01 / SM02)
        // 4.1 Solicitação PENDENTE de João para Thor (permite que Maria também solicite Thor e o funcionário teste RN03)
        solicitacaoRepo.save(new SolicitacaoAdocao(adotanteJoao, thor));

        // 4.2 Solicitação APROVADA de Maria para Mel (Mel fica RESERVADO - RN02)
        SolicitacaoAdocao solMel = new SolicitacaoAdocao(adotanteMaria, mel);
        solMel.aprovar(funcAna);
        animalRepo.save(mel);
        solicitacaoRepo.save(solMel);

        // 4.3 Solicitação CONCLUIDA de João para Simba (Simba fica ADOTADO - RN02/RF06 + Acompanhamento RF08/RN08)
        SolicitacaoAdocao solSimba = new SolicitacaoAdocao(adotanteJoao, simba);
        solSimba.aprovar(funcAna);
        solSimba.concluir();
        animalRepo.save(simba);
        solSimba = solicitacaoRepo.save(solSimba);

        acompRepo.save(new Acompanhamento(
                solSimba,
                funcCarlos,
                "Excelente adaptação e saúde perfeita",
                "Visita pós-adoção de 15 dias: animal bem alimentado, ambiente telado e seguro."
        ));
    }
}
