package br.edu.ufersa.aps.adocao.repository;

import br.edu.ufersa.aps.adocao.domain.entity.Animal;
import br.edu.ufersa.aps.adocao.domain.enums.StatusAnimal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnimalRepository extends JpaRepository<Animal, Long> {

    List<Animal> findByStatusOrderByIdAsc(StatusAnimal status);

    default Animal salvar(Animal animal) {
        return save(animal);
    }
}
