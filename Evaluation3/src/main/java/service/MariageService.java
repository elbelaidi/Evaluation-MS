package service;

import dao.IDao;
import Beans.Mariage;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import javax.transaction.Transactional;

import org.springframework.stereotype.Service;

import java.util.List;

@Service // Annotation Spring/Jakarta EE pour déclarer ceci comme un bean de service
public class MariageService implements IDao<Mariage> {

    // L'EntityManager est l'interface clé pour interagir avec la persistance.
    @PersistenceContext 
    private EntityManager entityManager;

    /**
     * Crée et persiste un nouveau mariage dans la base de données.
     * @param o L'objet Mariage à créer.
     * @return L'objet Mariage persistant.
     */
    @Override
    @Transactional
    public Mariage create(Mariage o) {
        // En JPA/Hibernate, persist() attache l'entité à la session de persistance.
        entityManager.persist(o);
        return o;
    }

    /**
     * Met à jour les informations d'un mariage existant.
     * @param o L'objet Mariage avec les modifications.
     * @return L'objet Mariage mis à jour.
     */
    @Override
    @Transactional
    public Mariage update(Mariage o) {
        // merge() prend l'entité et la fusionne avec l'état actuel de la DB.
        return entityManager.merge(o);
    }

    /**
     * Supprime un mariage de la base de données.
     * @param o L'objet Mariage à supprimer.
     */
    @Override
    @Transactional
    public void delete(Mariage o) {
        // Pour supprimer, l'entité doit être dans l'état "managed". 
        // Si elle est "detached", merge() la rattache avant remove().
        if (!entityManager.contains(o)) {
            o = entityManager.merge(o);
        }
        entityManager.remove(o);
    }

    /**
     * Récupère un mariage par son identifiant.
     * @param id L'identifiant du mariage.
     * @return L'objet Mariage trouvé, ou null s'il n'existe pas.
     */
    @Override
    public Mariage findById(int id) {
        // find() est la méthode la plus simple pour récupérer par ID.
        return entityManager.find(Mariage.class, id);
    }

    /**
     * Récupère la liste de tous les mariages.
     * @return Une liste de tous les objets Mariage.
     */
    @Override
    public List<Mariage> findAll() {
        // JPQL (Java Persistence Query Language) est similaire à SQL mais utilise les noms d'entités et d'attributs Java.
        TypedQuery<Mariage> query = entityManager.createQuery("SELECT m FROM Mariage m", Mariage.class);
        return query.getResultList();
    }
}