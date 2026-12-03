package br.edu.ufersa.aps.adocao.controller;

import br.edu.ufersa.aps.adocao.config.DataSeeder;
import br.edu.ufersa.aps.adocao.domain.entity.*;
import br.edu.ufersa.aps.adocao.domain.enums.PerfilUsuario;
import br.edu.ufersa.aps.adocao.domain.enums.PorteAnimal;
import br.edu.ufersa.aps.adocao.domain.exception.RegraNegocioException;
import br.edu.ufersa.aps.adocao.domain.security.SenhaHashUtil;
import br.edu.ufersa.aps.adocao.domain.validation.ValidadorCadastro;
import br.edu.ufersa.aps.adocao.repository.AdotanteRepository;
import br.edu.ufersa.aps.adocao.repository.FuncionarioRepository;
import br.edu.ufersa.aps.adocao.service.AcompanhamentoService;
import br.edu.ufersa.aps.adocao.service.AdocaoService;
import br.edu.ufersa.aps.adocao.service.AnimalService;
import br.edu.ufersa.aps.adocao.service.EmailService;
import jakarta.servlet.http.HttpSession;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
public class AdocaoController {

    private final AdocaoService adocaoService;
    private final AnimalService animalService;
    private final AcompanhamentoService acompanhamentoService;
    private final EmailService emailService;
    private final AdotanteRepository adotanteRepo;
    private final FuncionarioRepository funcionarioRepo;
    private final DataSeeder dataSeeder;

    public AdocaoController(AdocaoService adocaoService,
                            AnimalService animalService,
                            AcompanhamentoService acompanhamentoService,
                            EmailService emailService,
                            AdotanteRepository adotanteRepo,
                            FuncionarioRepository funcionarioRepo,
                            DataSeeder dataSeeder) {
        this.adocaoService = adocaoService;
        this.animalService = animalService;
        this.acompanhamentoService = acompanhamentoService;
        this.emailService = emailService;
        this.adotanteRepo = adotanteRepo;
        this.funcionarioRepo = funcionarioRepo;
        this.dataSeeder = dataSeeder;
    }

    // =========================================================================
    // MÉTODOS PÚBLICOS MODELADOS NO DIAGRAMA CP02 / SD01 / SD02
    // =========================================================================

    /**
     * CP02: + listarAnimaisDisponiveis(especie : String, porte : PorteAnimal) : List
     */
    public List<Animal> listarAnimaisDisponiveis(String especie, PorteAnimal porte) {
        return animalService.listarDisponiveis(especie, porte, 0);
    }

    /**
     * CP02 / SD01: + solicitarAdocao(adotanteId : long, animalId : long) : SolicitacaoAdocao
     */
    public SolicitacaoAdocao solicitarAdocao(long adotanteId, long animalId) {
        return adocaoService.solicitar(adotanteId, animalId);
    }

    /**
     * CP02 / SD02: + analisarSolicitacao(solicitacaoId : long, funcId : long, aprovar : boolean, justificativa : String) : void
     */
    public void analisarSolicitacao(long solicitacaoId, long funcId, boolean aprovar, String justificativa) {
        if (aprovar) {
            adocaoService.aprovar(solicitacaoId, funcId);
        } else {
            adocaoService.rejeitar(solicitacaoId, funcId, justificativa);
        }
    }

    /**
     * CP02: + concluirAdocao(solicitacaoId : long, funcId : long) : void
     */
    public void concluirAdocao(long solicitacaoId, long funcId) {
        adocaoService.concluir(solicitacaoId, funcId);
    }

    /**
     * CP02: + registrarAcompanhamento(solicitacaoId : long, funcId : long, condicao : String, obs : String) : void
     */
    public void registrarAcompanhamento(long solicitacaoId, long funcId, String condicao, String obs) {
        acompanhamentoService.registrar(solicitacaoId, funcId, condicao, obs);
    }

    /**
     * CP02: + cadastrarFuncionario(adminId : long, novoFunc : Funcionario) : Funcionario
     */
    public Funcionario cadastrarFuncionario(long adminId, Funcionario novoFunc) {
        Funcionario admin = funcionarioRepo.findById(adminId)
                .orElseThrow(() -> new RegraNegocioException("RN09", "Usuário executor não encontrado."));
        if (!admin.isAdministrador()) {
            throw new RegraNegocioException("RN09", "Apenas usuários com perfil ADMINISTRADOR podem cadastrar novos funcionários.");
        }
        if (novoFunc == null || novoFunc.getEmail() == null || novoFunc.getEmail().isBlank()
                || novoFunc.getMatricula() == null || novoFunc.getMatricula().isBlank()) {
            throw new RegraNegocioException("RF11", "Nome, e-mail, matrícula e cargo do funcionário são obrigatórios.");
        }
        if (adotanteRepo.findByEmailIgnoreCase(novoFunc.getEmail().trim()).isPresent()
                || funcionarioRepo.findByEmailIgnoreCase(novoFunc.getEmail().trim()).isPresent()) {
            throw new RegraNegocioException("RF11", "Já existe um usuário cadastrado com este e-mail.");
        }
        if (funcionarioRepo.findByMatriculaIgnoreCase(novoFunc.getMatricula().trim()).isPresent()) {
            throw new RegraNegocioException("RF11", "Já existe um funcionário cadastrado com a matrícula '" + novoFunc.getMatricula() + "'.");
        }
        return funcionarioRepo.salvar(novoFunc);
    }

    /**
     * CP02: + removerFuncionario(adminId : long, funcId : long) : void
     */
    @Transactional
    public void removerFuncionario(long adminId, long funcId) {
        Funcionario admin = funcionarioRepo.findById(adminId)
                .orElseThrow(() -> new RegraNegocioException("RN09", "Usuário executor não encontrado."));
        if (!admin.isAdministrador()) {
            throw new RegraNegocioException("RN09", "Apenas usuários com perfil ADMINISTRADOR podem remover funcionários.");
        }
        if (adminId == funcId) {
            throw new RegraNegocioException("RN09", "O administrador não pode remover sua própria conta ativa.");
        }
        Funcionario alvo = funcionarioRepo.findById(funcId)
                .orElseThrow(() -> new RegraNegocioException("RF11", "Funcionário não encontrado."));
        if (!alvo.getSolicitacoesAnalisadas().isEmpty() || !alvo.getAcompanhamentos().isEmpty()) {
            throw new RegraNegocioException("RN09",
                    "Não é possível remover o funcionário '" + alvo.getNome() + "' pois ele possui histórico de análises ou acompanhamentos vinculados.");
        }
        funcionarioRepo.remover(funcId);
    }

    // =========================================================================
    // ROTAS DE AUTENTICAÇÃO E AUTOCADASTRO (UC01: Autenticar-se / Cadastrar-se)
    // =========================================================================

    @GetMapping("/login")
    public String telaLogin(HttpSession session, Model model) {
        if (session.getAttribute("usuarioLogadoId") != null) {
            return "redirect:/";
        }
        model.addAttribute("adotantesDemo", adotanteRepo.findAll());
        model.addAttribute("funcionariosDemo", funcionarioRepo.findAll());
        return "login";
    }

    @GetMapping("/cadastro")
    public String telaCadastro(HttpSession session) {
        if (session.getAttribute("usuarioLogadoId") != null) {
            return "redirect:/";
        }
        return "cadastro";
    }

    @GetMapping("/api/adotantes/verificar-cpf")
    @ResponseBody
    public Map<String, Object> verificarCpf(@RequestParam String cpf) {
        try {
            String cpfFormatado = ValidadorCadastro.validarEFormatarCpf(cpf);
            if (cpfJaCadastrado(cpfFormatado, null)) {
                return Map.of(
                        "valido", true,
                        "disponivel", false,
                        "mensagem", "Este CPF já está cadastrado no sistema."
                );
            }
            return Map.of(
                    "valido", true,
                    "disponivel", true,
                    "mensagem", "CPF válido e disponível."
            );
        } catch (RegraNegocioException e) {
            return Map.of(
                    "valido", false,
                    "disponivel", false,
                    "mensagem", e.getMessage()
            );
        }
    }

    private boolean cpfJaCadastrado(String cpfFormatado, Long ignorarAdotanteId) {
        String digitosAlvo = cpfFormatado.replaceAll("\\D", "");
        return adotanteRepo.findAll().stream()
                .filter(a -> ignorarAdotanteId == null || !a.getId().equals(ignorarAdotanteId))
                .map(Adotante::getCpf)
                .filter(c -> c != null && !c.isBlank())
                .map(c -> c.replaceAll("\\D", ""))
                .anyMatch(digitosAlvo::equals);
    }

    @PostMapping("/login")
    public String autenticar(@RequestParam String email,
                             @RequestParam String senha,
                             HttpSession session,
                             RedirectAttributes redirect) {
        try {
            String emailValidado = ValidadorCadastro.validarEFormatarEmail(email);
            ValidadorCadastro.validarSenhaLogin(senha);

            var adotanteOpt = adotanteRepo.findByEmailIgnoreCase(emailValidado);
            if (adotanteOpt.isPresent() && adotanteOpt.get().autenticar(emailValidado, senha)) {
                Adotante ad = adotanteOpt.get();
                session.setAttribute("usuarioLogadoId", ad.getId());
                session.setAttribute("perfilLogado", ad.getPerfil().name());
                redirect.addFlashAttribute("msgSucesso", "Bem-vindo(a), " + ad.getNome() + "! Você está autenticado(a) como Adotante.");
                return "redirect:/";
            }

            var funcOpt = funcionarioRepo.findByEmailIgnoreCase(emailValidado);
            if (funcOpt.isPresent() && funcOpt.get().autenticar(emailValidado, senha)) {
                Funcionario fn = funcOpt.get();
                session.setAttribute("usuarioLogadoId", fn.getId());
                session.setAttribute("perfilLogado", fn.getPerfil().name());
                String papelMsg = fn.isAdministrador() ? "Painel do Administrador" : "Painel do Funcionário";
                redirect.addFlashAttribute("msgSucesso", "Bem-vindo(a), " + fn.getNome() + " [" + fn.getMatricula() + "]! " + papelMsg + " carregado.");
                return "redirect:/";
            }

            redirect.addFlashAttribute("msgErro", "E-mail ou senha inválidos. Verifique suas credenciais.");
            return "redirect:/login";
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("msgErro", "[" + e.getCodigoRegra() + "] " + e.getMessage());
            return "redirect:/login";
        }
    }

    @PostMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes redirect) {
        session.invalidate();
        redirect.addFlashAttribute("msgSucesso", "Sessão encerrada com sucesso.");
        return "redirect:/login";
    }

    // =========================================================================
    // ROTA PRINCIPAL POR PERFIL (ADOTANTE vs FUNCIONARIO)
    // =========================================================================

    @GetMapping("/")
    public String index(@RequestParam(required = false) String especie,
                        @RequestParam(required = false) PorteAnimal porte,
                        @RequestParam(required = false, defaultValue = "0") int idadeMax,
                        HttpSession session,
                        Model model) {
        Long usuarioId = (Long) session.getAttribute("usuarioLogadoId");
        String perfilStr = (String) session.getAttribute("perfilLogado");

        if (usuarioId == null || perfilStr == null) {
            return "redirect:/login";
        }

        List<Animal> todosAnimais = animalService.listarTodos();
        List<String> especiesDisponiveis = new ArrayList<>(List.of("Cachorro", "Gato", "Ave", "Coelho", "Outro"));
        todosAnimais.stream()
                .map(Animal::getEspecie)
                .filter(e -> e != null && !e.isBlank() && especiesDisponiveis.stream().noneMatch(x -> x.equalsIgnoreCase(e)))
                .forEach(especiesDisponiveis::add);

        List<String> racasDisponiveis = new ArrayList<>(List.of(
                "SRD (Sem Raça Definida)",
                "SRD (Vira-lata)",
                "Labrador Mestiço",
                "Poodle Mestiço",
                "Pastor Alemão",
                "Pinscher",
                "Shih Tzu",
                "Golden Retriever",
                "Bulldog",
                "Siamês Mestiço",
                "SRD Laranja",
                "Persa",
                "Angorá",
                "Outra"
        ));
        todosAnimais.stream()
                .map(Animal::getRaca)
                .filter(r -> r != null && !r.isBlank() && racasDisponiveis.stream().noneMatch(x -> x.equalsIgnoreCase(r)))
                .forEach(racasDisponiveis::add);

        model.addAttribute("especies", especiesDisponiveis);
        model.addAttribute("racas", racasDisponiveis);
        model.addAttribute("portes", PorteAnimal.values());
        model.addAttribute("perfilLogado", perfilStr);

        if (PerfilUsuario.ADOTANTE.name().equals(perfilStr)) {
            var adotanteOpt = adotanteRepo.findById(usuarioId);
            if (adotanteOpt.isEmpty()) {
                session.invalidate();
                return "redirect:/login";
            }
            Adotante adotante = adotanteOpt.get();
            model.addAttribute("adotanteLogado", adotante);
            model.addAttribute("animaisDisponiveis", animalService.listarDisponiveis(especie, porte, idadeMax));
            model.addAttribute("minhasSolicitacoes", adocaoService.listarPorAdotante(adotante.getId()));
            model.addAttribute("filtroEspecie", especie);
            model.addAttribute("filtroPorte", porte);
            model.addAttribute("filtroIdadeMax", idadeMax > 0 ? idadeMax : null);
        } else if (PerfilUsuario.FUNCIONARIO.name().equals(perfilStr)
                || PerfilUsuario.ADMINISTRADOR.name().equals(perfilStr)) {
            var funcOpt = funcionarioRepo.findById(usuarioId);
            if (funcOpt.isEmpty()) {
                session.invalidate();
                return "redirect:/login";
            }
            Funcionario funcionario = funcOpt.get();
            model.addAttribute("funcionarioLogado", funcionario);
            model.addAttribute("isAdmin", funcionario.isAdministrador());
            model.addAttribute("todosAnimais", todosAnimais);
            model.addAttribute("solicitacoes", adocaoService.listarTodas());
            model.addAttribute("acompanhamentos", acompanhamentoService.listarTodos());
            model.addAttribute("adotantes", adotanteRepo.findAll());
            model.addAttribute("funcionarios", funcionarioRepo.listarTodos());
        }

        return "index";
    }

    // =========================================================================
    // ROTAS DE NEGÓCIO (ADOTANTE E FUNCIONÁRIO)
    // =========================================================================

    @PostMapping("/adotantes/cadastrar")
    public String cadastrarAdotante(@RequestParam String nome,
                                    @RequestParam String email,
                                    @RequestParam String senha,
                                    @RequestParam(required = false) String cpf,
                                    @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataNascimento,
                                    @RequestParam(required = false) String telefone,
                                    @RequestParam(required = false) String endereco,
                                    @RequestParam(defaultValue = "true") boolean autoLogin,
                                    HttpSession session,
                                    RedirectAttributes redirect) {
        try {
            if (nome == null || nome.trim().length() < 3) {
                throw new RegraNegocioException("VALIDACAO", "Informe o nome completo (mínimo 3 caracteres).");
            }
            String emailValidado = ValidadorCadastro.validarEFormatarEmail(email);
            ValidadorCadastro.validarSenhaCadastro(senha);
            String cpfFormatado = ValidadorCadastro.validarEFormatarCpf(cpf);
            LocalDate dataValidada = ValidadorCadastro.validarDataNascimento(dataNascimento);
            String telefoneFormatado = ValidadorCadastro.validarEFormatarTelefone(telefone);
            if (endereco == null || endereco.trim().length() < 5) {
                throw new RegraNegocioException("VALIDACAO", "Informe o endereço completo.");
            }

            if (adotanteRepo.findByEmailIgnoreCase(emailValidado).isPresent()
                    || funcionarioRepo.findByEmailIgnoreCase(emailValidado).isPresent()) {
                throw new RegraNegocioException("RF02", "Já existe um usuário cadastrado com este e-mail.");
            }
            if (cpfJaCadastrado(cpfFormatado, null)) {
                throw new RegraNegocioException("RF02", "Este CPF já está cadastrado no sistema.");
            }

            Adotante novo = adotanteRepo.save(new Adotante(
                    nome.trim(), emailValidado, senha, cpfFormatado, dataValidada, telefoneFormatado, endereco.trim()
            ));
            if (autoLogin) {
                session.setAttribute("usuarioLogadoId", novo.getId());
                session.setAttribute("perfilLogado", novo.getPerfil().name());
                redirect.addFlashAttribute("msgSucesso", "Cadastro realizado com sucesso! Bem-vindo(a), " + novo.getNome() + ".");
                return "redirect:/";
            }
            redirect.addFlashAttribute("msgSucesso", "Adotante '" + novo.getNome() + "' cadastrado com sucesso.");
            return "redirect:/";
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("msgErro", "[" + e.getCodigoRegra() + "] " + e.getMessage());
            return autoLogin ? "redirect:/cadastro" : "redirect:/";
        }
    }

    @PostMapping("/adotantes/atualizar")
    public String atualizarAdotante(@RequestParam long adotanteId,
                                    @RequestParam String nome,
                                    @RequestParam(required = false) String cpf,
                                    @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataNascimento,
                                    @RequestParam(required = false) String telefone,
                                    @RequestParam(required = false) String endereco,
                                    RedirectAttributes redirect) {
        try {
            Adotante adotante = adotanteRepo.findById(adotanteId)
                    .orElseThrow(() -> new RegraNegocioException("RF02", "Adotante não encontrado."));
            if (nome == null || nome.trim().length() < 3) {
                throw new RegraNegocioException("VALIDACAO", "Informe o nome completo (mínimo 3 caracteres).");
            }
            String cpfFormatado = ValidadorCadastro.validarEFormatarCpf(cpf);
            LocalDate dataValidada = ValidadorCadastro.validarDataNascimento(dataNascimento);
            String telefoneFormatado = ValidadorCadastro.validarEFormatarTelefone(telefone);
            if (endereco == null || endereco.trim().length() < 5) {
                throw new RegraNegocioException("VALIDACAO", "Informe o endereço completo.");
            }
            if (cpfJaCadastrado(cpfFormatado, adotanteId)) {
                throw new RegraNegocioException("RF02", "Já existe outro adotante cadastrado com este CPF.");
            }

            adotante.setNome(nome.trim());
            adotante.setCpf(cpfFormatado);
            adotante.setDataNascimento(dataValidada);
            adotante.setTelefone(telefoneFormatado);
            adotante.setEndereco(endereco.trim());
            adotanteRepo.save(adotante);
            redirect.addFlashAttribute("msgSucesso", "Dados cadastrais de '" + adotante.getNome() + "' atualizados com sucesso.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("msgErro", "[" + e.getCodigoRegra() + "] " + e.getMessage());
        }
        return "redirect:/";
    }

    @PostMapping("/adotantes/{id}/remover")
    public String rotaRemoverAdotante(@PathVariable long id,
                                      @RequestParam(required = false) Long adminId,
                                      HttpSession session,
                                      RedirectAttributes redirect) {
        try {
            Long sessaoId = (Long) session.getAttribute("usuarioLogadoId");
            long executorId = (sessaoId != null) ? sessaoId : (adminId != null ? adminId : -1L);
            adocaoService.removerAdotante(executorId, id);
            redirect.addFlashAttribute("msgSucesso", "Adotante removido com sucesso pelo Administrador.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("msgErro", "[" + e.getCodigoRegra() + "] " + e.getMessage());
        }
        return "redirect:/";
    }

    @PostMapping("/animais/cadastrar")
    public String cadastrarAnimal(@RequestParam String nome,
                                  @RequestParam String especie,
                                  @RequestParam String raca,
                                  @RequestParam int idade,
                                  @RequestParam PorteAnimal porte,
                                  @RequestParam String sexo,
                                  @RequestParam String descricao,
                                  RedirectAttributes redirect) {
        try {
            Animal novo = animalService.cadastrar(new Animal(nome, especie, raca, idade, porte, sexo, descricao));
            redirect.addFlashAttribute("msgSucesso", "Animal '" + novo.getNome() + "' cadastrado com status DISPONIVEL.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("msgErro", "[" + e.getCodigoRegra() + "] " + e.getMessage());
        }
        return "redirect:/";
    }

    @PostMapping("/animais/atualizar")
    public String atualizarAnimal(@RequestParam long id,
                                  @RequestParam String nome,
                                  @RequestParam String especie,
                                  @RequestParam String raca,
                                  @RequestParam int idade,
                                  @RequestParam PorteAnimal porte,
                                  @RequestParam String sexo,
                                  @RequestParam String descricao,
                                  RedirectAttributes redirect) {
        try {
            Animal animal = new Animal(nome, especie, raca, idade, porte, sexo, descricao);
            animal.setId(id);
            animalService.atualizar(animal);
            redirect.addFlashAttribute("msgSucesso", "Dados do animal '" + nome + "' atualizados com sucesso.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("msgErro", "[" + e.getCodigoRegra() + "] " + e.getMessage());
        }
        return "redirect:/";
    }

    @PostMapping("/animais/{id}/remover")
    public String removerOuInativarAnimal(@PathVariable long id, RedirectAttributes redirect) {
        try {
            animalService.removerOuInativar(id);
            redirect.addFlashAttribute("msgSucesso", "Operação de remoção/inativação do animal concluída.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("msgErro", "[" + e.getCodigoRegra() + "] " + e.getMessage());
        }
        return "redirect:/";
    }

    @PostMapping("/animais/{id}/inativar")
    public String inativarAnimal(@PathVariable long id, RedirectAttributes redirect) {
        try {
            Animal animal = animalService.inativar(id);
            redirect.addFlashAttribute("msgSucesso", "Animal '" + animal.getNome() + "' marcado como INATIVO preservando seu histórico.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("msgErro", "[" + e.getCodigoRegra() + "] " + e.getMessage());
        }
        return "redirect:/";
    }

    @PostMapping("/adocoes/solicitar")
    public String rotaSolicitarAdocao(@RequestParam long adotanteId,
                                      @RequestParam long animalId,
                                      RedirectAttributes redirect) {
        try {
            SolicitacaoAdocao solicitacao = solicitarAdocao(adotanteId, animalId);
            redirect.addFlashAttribute("msgSucesso",
                    "Solicitação #" + solicitacao.getId() + " criada com status PENDENTE para o animal '"
                            + solicitacao.getAnimal().getNome() + "'.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("msgErro", "[" + e.getCodigoRegra() + "] " + e.getMessage());
        }
        return "redirect:/";
    }

    @PostMapping("/adocoes/{id}/iniciar-analise")
    public String rotaIniciarAnalise(@PathVariable long id,
                                     @RequestParam long funcId,
                                     RedirectAttributes redirect) {
        try {
            SolicitacaoAdocao s = adocaoService.iniciarAnalise(id, funcId);
            redirect.addFlashAttribute("msgSucesso",
                    "Solicitação #" + s.getId() + " colocada EM_ANALISE pelo funcionário " + s.getAnalista().getNome() + ".");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("msgErro", "[" + e.getCodigoRegra() + "] " + e.getMessage());
        }
        return "redirect:/";
    }

    @PostMapping("/adocoes/{id}/analisar")
    public String rotaAnalisarSolicitacao(@PathVariable long id,
                                          @RequestParam long funcId,
                                          @RequestParam boolean aprovar,
                                          @RequestParam(required = false) String justificativa,
                                          RedirectAttributes redirect) {
        try {
            analisarSolicitacao(id, funcId, aprovar, justificativa);
            if (aprovar) {
                redirect.addFlashAttribute("msgSucesso",
                        "Solicitação #" + id + " APROVADA! O animal passou para RESERVADO (RN02) e demais solicitações pendentes foram encerradas automaticamente (RN03).");
            } else {
                redirect.addFlashAttribute("msgSucesso",
                        "Solicitação #" + id + " REJEITADA com justificativa registrada (RN05).");
            }
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("msgErro", "[" + e.getCodigoRegra() + "] " + e.getMessage());
        }
        return "redirect:/";
    }

    @PostMapping("/adocoes/{id}/concluir")
    public String rotaConcluirAdocao(@PathVariable long id,
                                     @RequestParam long funcId,
                                     RedirectAttributes redirect) {
        try {
            concluirAdocao(id, funcId);
            redirect.addFlashAttribute("msgSucesso",
                    "Adoção da solicitação #" + id + " CONCLUIDA! O animal agora está marcado como ADOTADO.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("msgErro", "[" + e.getCodigoRegra() + "] " + e.getMessage());
        }
        return "redirect:/";
    }

    @PostMapping("/adocoes/{id}/cancelar")
    public String rotaCancelarSolicitacao(@PathVariable long id,
                                          @RequestParam long adotanteId,
                                          RedirectAttributes redirect) {
        try {
            adocaoService.cancelar(id, adotanteId);
            redirect.addFlashAttribute("msgSucesso",
                    "Solicitação #" + id + " CANCELADA com sucesso.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("msgErro", "[" + e.getCodigoRegra() + "] " + e.getMessage());
        }
        return "redirect:/";
    }

    @PostMapping("/acompanhamentos/registrar")
    public String rotaRegistrarAcompanhamento(@RequestParam long solicitacaoId,
                                              @RequestParam long funcId,
                                              @RequestParam String condicao,
                                              @RequestParam(required = false, defaultValue = "") String observacoes,
                                              @RequestParam(value = "fotos", required = false) List<MultipartFile> fotos,
                                              RedirectAttributes redirect) {
        try {
            Acompanhamento salvo = acompanhamentoService.registrar(solicitacaoId, funcId, condicao, observacoes, fotos);
            int qtdFotos = salvo.getFotos().size();
            String msgFotos = qtdFotos > 0
                    ? " com " + qtdFotos + (qtdFotos == 1 ? " foto anexada" : " fotos anexadas")
                    : "";
            redirect.addFlashAttribute("msgSucesso",
                    "Acompanhamento pós-adoção registrado com sucesso para a solicitação #" + solicitacaoId + msgFotos + ".");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("msgErro", "[" + e.getCodigoRegra() + "] " + e.getMessage());
        }
        return "redirect:/";
    }

    @GetMapping("/uploads/acompanhamentos/{nomeArquivo}")
    @ResponseBody
    public ResponseEntity<Resource> servirFotoAcompanhamento(@PathVariable String nomeArquivo) {
        try {
            Path caminho = acompanhamentoService.resolverCaminhoFoto(nomeArquivo);
            if (caminho == null) {
                return ResponseEntity.notFound().build();
            }
            Resource resource = new UrlResource(caminho.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                return ResponseEntity.notFound().build();
            }
            String contentType = Files.probeContentType(caminho);
            MediaType mediaType = (contentType != null)
                    ? MediaType.parseMediaType(contentType)
                    : MediaType.APPLICATION_OCTET_STREAM;
            return ResponseEntity.ok()
                    .contentType(mediaType)
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/funcionarios/cadastrar")
    public String rotaCadastrarFuncionario(@RequestParam long adminId,
                                           @RequestParam String nome,
                                           @RequestParam String email,
                                           @RequestParam String matricula,
                                           @RequestParam String cargo,
                                           @RequestParam(defaultValue = "FUNCIONARIO") PerfilUsuario perfil,
                                           RedirectAttributes redirect) {
        try {
            String emailValidado = ValidadorCadastro.validarEFormatarEmail(email);
            String senhaGerada = SenhaHashUtil.gerarSenhaTemporaria(10);
            PerfilUsuario perfilEfetivo = (perfil == PerfilUsuario.ADMINISTRADOR)
                    ? PerfilUsuario.ADMINISTRADOR
                    : PerfilUsuario.FUNCIONARIO;

            Funcionario novo = cadastrarFuncionario(
                    adminId,
                    new Funcionario(nome.trim(), emailValidado, senhaGerada, matricula.trim(), cargo.trim(), perfilEfetivo)
            );
            EmailService.ResultadoEnvio envio = emailService.enviarCredenciaisNovoFuncionario(novo, senhaGerada);

            redirect.addFlashAttribute("msgSucesso",
                    "Funcionário '" + novo.getNome() + "' [" + novo.getMatricula() + "] cadastrado com perfil "
                            + novo.getPerfil() + ". " + envio.detalhe());
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("msgErro", "[" + e.getCodigoRegra() + "] " + e.getMessage());
        }
        return "redirect:/";
    }

    @PostMapping("/funcionarios/{id}/remover")
    public String rotaRemoverFuncionario(@PathVariable long id,
                                         @RequestParam long adminId,
                                         RedirectAttributes redirect) {
        try {
            removerFuncionario(adminId, id);
            redirect.addFlashAttribute("msgSucesso", "Funcionário removido com sucesso.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("msgErro", "[" + e.getCodigoRegra() + "] " + e.getMessage());
        }
        return "redirect:/";
    }

    @PostMapping("/demo/reset")
    public String resetarDadosDemo(HttpSession session, RedirectAttributes redirect) {
        dataSeeder.resetarEPopular();
        session.invalidate();
        redirect.addFlashAttribute("msgSucesso", "Banco de dados restaurado para os dados iniciais de demonstração (Seed). Faça login novamente.");
        return "redirect:/login";
    }
}
