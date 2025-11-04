package service;

import java.util.*;

import javax.persistence.*;
import javax.transaction.Transactional;

import org.springframework.stereotype.Service;

import Beans.*;
import dao.IDao;

@Service
public class FemmeService implements IDao<Femme> {
    
    @PersistenceContext
    private EntityManager entityManager;

    // --- Implémentation des méthodes CRUD de IDao ---

    @Override
    @Transactional // Nécessaire pour les opérations qui modifient la base
    public Femme create(Femme o) {
        entityManager.persist(o);
        return o;
    }

    @Override
    @Transactional
    public void delete(Femme o) {
        // L'entité doit être attachée pour être supprimée
        if (entityManager.contains(o)) {
            entityManager.remove(o);
        } else {
            // Si l'objet est détaché, le fusionner avant de le supprimer
            entityManager.remove(entityManager.merge(o));
        }
    }

    @Override
    @Transactional
    public Femme update(Femme o) {
        return entityManager.merge(o);
    }

    @Override
    public List<Femme> findAll() {
        TypedQuery<Femme> query = entityManager.createQuery("SELECT f FROM Femme f", Femme.class);
        return query.getResultList();
    }

    @Override
    public Femme findById(int id) {
        // Optionnel : utiliser un JOIN FETCH si vous prévoyez d'accéder aux mariages de la Femme
        // en dehors de ce service (pour éviter la LazyInitializationException).
        // Si vous n'en avez pas besoin, la simple méthode find est plus performante :
        return entityManager.find(Femme.class, id); 
    }
    
    // --- Méthodes spécifiques de l'exercice (déjà correctement définies) ---

    // Méthode spécifique : Femme la plus âgée (JPQL)
    public Femme findOldestWoman() {
        String jpql = "SELECT f FROM Femme f ORDER BY f.dateNaissance ASC";
        try {
            return entityManager.createQuery(jpql, Femme.class)
                                .setMaxResults(1)
                                .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    // Méthode spécifique : Nombre d'enfants via Requête Native Nommée
    // (Nécessite que la requête nommée soit correctement définie dans l'entité Femme)
    public long countNbrEnfantsEntreDates(int femmeId, Date dateDebut, Date dateFin) {
        // TemporalType.DATE est essentiel pour comparer correctement les dates
        Object result = entityManager.createNamedQuery("Femme.nombreEnfantsEntreDates") 
                .setParameter("femmeId", femmeId)
                .setParameter("dateDebut", dateDebut, TemporalType.DATE)
                .setParameter("dateFin", dateFin, TemporalType.DATE)
                .getSingleResult();
                
        // Le résultat peut être Long ou BigDecimal selon la DB (PostgreSQL renvoie souvent Long/BigInteger)
        return result != null ? ((Number) result).longValue() : 0;
    }
    
    // Méthode spécifique : Femmes mariées au moins deux fois via Requête Nommée (JPQL)
    // (Nécessite que la requête nommée soit correctement définie dans l'entité Femme)
    public List<Femme> findMarriesTwoTimesOrMore() {
        return entityManager.createNamedQuery("Femme.marieDeuxFoisOuPlus", Femme.class)
                .getResultList();
    }
}