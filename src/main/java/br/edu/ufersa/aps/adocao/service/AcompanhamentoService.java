package br.edu.ufersa.aps.adocao.service;

import br.edu.ufersa.aps.adocao.domain.entity.Acompanhamento;
import br.edu.ufersa.aps.adocao.domain.entity.Funcionario;
import br.edu.ufersa.aps.adocao.domain.entity.SolicitacaoAdocao;
import br.edu.ufersa.aps.adocao.domain.enums.StatusSolicitacao;
import br.edu.ufersa.aps.adocao.domain.exception.RegraNegocioException;
import br.edu.ufersa.aps.adocao.repository.AcompanhamentoRepository;
import br.edu.ufersa.aps.adocao.repository.FuncionarioRepository;
import br.edu.ufersa.aps.adocao.repository.SolicitacaoRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class AcompanhamentoService {

    private static final Map<String, String> EXTENSOES_PERMITIDAS = Map.of(
            "image/jpeg", ".jpg",
            "image/jpg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp",
            "image/gif", ".gif"
    );

    private final AcompanhamentoRepository acompRepo;
    private final SolicitacaoRepository solicitacaoRepo;
    private final FuncionarioRepository funcionarioRepo;
    private final Path diretorioUploads;

    public AcompanhamentoService(AcompanhamentoRepository acompRepo,
                                 SolicitacaoRepository solicitacaoRepo,
                                 FuncionarioRepository funcionarioRepo,
                                 @Value("${app.uploads.acompanhamentos-dir:./data/uploads/acompanhamentos}") String uploadsDir) {
        this.acompRepo = acompRepo;
        this.solicitacaoRepo = solicitacaoRepo;
        this.funcionarioRepo = funcionarioRepo;
        this.diretorioUploads = Paths.get(uploadsDir).toAbsolutePath().normalize();
    }

    /**
     * CP02 / RF08 / RN08 - Registra acompanhamento pós-adoção apenas para adoções CONCLUIDAS.
     */
    @Transactional
    public Acompanhamento registrar(long solicitacaoId, long funcId, String condicao, String observacoes) {
        return registrar(solicitacaoId, funcId, condicao, observacoes, null);
    }

    /**
     * RF08 / RN08 - Registra acompanhamento pós-adoção com anexo opcional de fotos.
     */
    @Transactional
    public Acompanhamento registrar(long solicitacaoId, long funcId, String condicao,
                                    String observacoes, List<MultipartFile> fotos) {
        SolicitacaoAdocao solicitacao = solicitacaoRepo.findById(solicitacaoId)
                .orElseThrow(() -> new RegraNegocioException("RF08", "Solicitação de adoção não encontrada."));
        Funcionario func = funcionarioRepo.findById(funcId)
                .orElseThrow(() -> new RegraNegocioException("RF08", "Funcionário não encontrado."));

        if (solicitacao.getStatus() != StatusSolicitacao.CONCLUIDA) {
            throw new RegraNegocioException("RN08",
                    "Acompanhamento pós-adoção só pode ser registrado para adoções concluídas (status atual: " + solicitacao.getStatus() + " - RN08).");
        }
        if (condicao == null || condicao.trim().isEmpty()) {
            throw new RegraNegocioException("RF08", "A condição do animal deve ser informada no acompanhamento.");
        }

        Acompanhamento acompanhamento = new Acompanhamento(solicitacao, func, condicao.trim(), observacoes);

        if (fotos != null && !fotos.isEmpty()) {
            for (MultipartFile arquivo : fotos) {
                if (arquivo == null || arquivo.isEmpty()) {
                    continue;
                }
                String nomeSalvo = salvarFoto(arquivo);
                acompanhamento.adicionarFoto(nomeSalvo);
            }
        }

        return acompRepo.save(acompanhamento);
    }

    private String salvarFoto(MultipartFile arquivo) {
        String contentType = arquivo.getContentType();
        String extensao = (contentType != null) ? EXTENSOES_PERMITIDAS.get(contentType.toLowerCase()) : null;
        if (extensao == null) {
            throw new RegraNegocioException("RF08",
                    "Formato de arquivo inválido ('" + arquivo.getOriginalFilename() + "'). Envie apenas imagens (JPG, PNG, WEBP ou GIF).");
        }
        try {
            Files.createDirectories(diretorioUploads);
            String nomeUnico = "acomp_" + UUID.randomUUID().toString().replace("-", "") + extensao;
            Path destino = diretorioUploads.resolve(nomeUnico).normalize();
            if (!destino.startsWith(diretorioUploads)) {
                throw new RegraNegocioException("RF08", "Caminho de destino inválido para a imagem.");
            }
            Files.copy(arquivo.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);
            return nomeUnico;
        } catch (IOException e) {
            throw new RegraNegocioException("RF08", "Não foi possível salvar a foto anexada: " + e.getMessage());
        }
    }

    public Path resolverCaminhoFoto(String nomeArquivo) {
        if (nomeArquivo == null || !nomeArquivo.matches("^[A-Za-z0-9_.-]+$")) {
            return null;
        }
        Path caminho = diretorioUploads.resolve(nomeArquivo).normalize();
        if (!caminho.startsWith(diretorioUploads) || !Files.exists(caminho)) {
            return null;
        }
        return caminho;
    }

    /**
     * CP02 / RF08 - Lista acompanhamentos vinculados a uma solicitação concluída.
     */
    public List<Acompanhamento> listarPorSolicitacao(long solicitacaoId) {
        return acompRepo.findBySolicitacaoIdOrderByDataRegistroDesc(solicitacaoId);
    }

    public List<Acompanhamento> listarTodos() {
        return acompRepo.findAllByOrderByIdDesc();
    }
}
