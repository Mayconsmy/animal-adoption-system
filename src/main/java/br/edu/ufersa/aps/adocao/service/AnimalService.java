package br.edu.ufersa.aps.adocao.service;

import br.edu.ufersa.aps.adocao.domain.entity.Animal;
import br.edu.ufersa.aps.adocao.domain.enums.PorteAnimal;
import br.edu.ufersa.aps.adocao.domain.enums.StatusAnimal;
import br.edu.ufersa.aps.adocao.domain.exception.RegraNegocioException;
import br.edu.ufersa.aps.adocao.repository.AnimalRepository;
import br.edu.ufersa.aps.adocao.repository.SolicitacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AnimalService {

    private final AnimalRepository animalRepo;
    private final SolicitacaoRepository solicitacaoRepo;

    public AnimalService(AnimalRepository animalRepo, SolicitacaoRepository solicitacaoRepo) {
        this.animalRepo = animalRepo;
        this.solicitacaoRepo = solicitacaoRepo;
    }

    /**
     * CP02 / RF01 - Cadastra um novo animal no abrigo com status inicial DISPONIVEL.
     */
    @Transactional
    public Animal cadastrar(Animal animal) {
        if (animal.getNome() == null || animal.getNome().isBlank()) {
            throw new RegraNegocioException("RF01", "O nome do animal é obrigatório.");
        }
        if (animal.getStatus() == null) {
            animal.setStatus(StatusAnimal.DISPONIVEL);
        }
        return animalRepo.salvar(animal);
    }

    /**
     * CP02 / RF03 / RN01 - Lista animais disponíveis com filtros opcionais de espécie, porte e idade máxima.
     */
    public List<Animal> listarDisponiveis(String especie, PorteAnimal porte, int idadeMax) {
        return animalRepo.findByStatusOrderByIdAsc(StatusAnimal.DISPONIVEL)
                .stream()
                .filter(a -> especie == null || especie.isBlank() || a.getEspecie().equalsIgnoreCase(especie.trim()))
                .filter(a -> porte == null || a.getPorte() == porte)
                .filter(a -> idadeMax <= 0 || a.getIdade() <= idadeMax)
                .collect(Collectors.toList());
    }

    public List<Animal> listarTodos() {
        return animalRepo.findAll();
    }

    public Animal buscarPorId(long animalId) {
        return animalRepo.findById(animalId)
                .orElseThrow(() -> new RegraNegocioException("RF01", "Animal não encontrado (ID: " + animalId + ")."));
    }

    /**
     * CP02 / RF01 - Atualiza os dados cadastrais de um animal.
     */
    @Transactional
    public Animal atualizar(Animal animal) {
        Animal existente = buscarPorId(animal.getId());
        existente.setNome(animal.getNome());
        existente.setEspecie(animal.getEspecie());
        existente.setRaca(animal.getRaca());
        existente.setIdade(animal.getIdade());
        existente.setPorte(animal.getPorte());
        existente.setSexo(animal.getSexo());
        existente.setDescricao(animal.getDescricao());
        return animalRepo.salvar(existente);
    }

    /**
     * CP02 / RF01 / RN07 - Impede exclusão física de animal adotado (ou com histórico), inativando-o.
     */
    @Transactional
    public void removerOuInativar(long animalId) {
        Animal animal = buscarPorId(animalId);
        if (animal.getStatus() == StatusAnimal.ADOTADO) {
            throw new RegraNegocioException("RN07",
                    "Animal adotado ('" + animal.getNome() + "') não pode ser excluído do sistema para preservar o histórico (RN07). Utilize a opção de inativar caso necessário.");
        }
        if (animal.getStatus() == StatusAnimal.RESERVADO) {
            throw new RegraNegocioException("RN07",
                    "Animal reservado ('" + animal.getNome() + "') possui adoção aprovada em andamento e não pode ser removido.");
        }
        boolean possuiHistorico = !solicitacaoRepo.findByAnimalIdOrderByDataSolicitacaoDesc(animalId).isEmpty();
        if (possuiHistorico) {
            animal.inativar();
            animalRepo.salvar(animal);
        } else {
            animalRepo.delete(animal);
        }
    }

    /**
     * RN07 / SM02 - Inativa o animal explicitamente preservando o histórico.
     */
    @Transactional
    public Animal inativar(long animalId) {
        Animal animal = buscarPorId(animalId);
        animal.inativar();
        return animalRepo.salvar(animal);
    }
}
