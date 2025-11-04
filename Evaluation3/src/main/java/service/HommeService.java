package service;

import java.util.*;
import java.text.SimpleDateFormat;
import javax.persistence.*;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import javax.transaction.Transactional;

import org.springframework.stereotype.Service;

import Beans.*;
import dao.IDao;

@Service
public class HommeService implements IDao<Homme> {
    
    @PersistenceContext
    private EntityManager entityManager;

    // --- Implémentation des méthodes CRUD de IDao ---

    @Override
    @Transactional // Nécessaire pour les opérations qui modifient la base
    public Homme create(Homme o) {
        entityManager.persist(o);
        return o;
    }

    @Override
    @Transactional
    public void delete(Homme o) {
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
    public Homme update(Homme o) {
        return entityManager.merge(o);
    }

    @Override
    public List<Homme> findAll() {
        TypedQuery<Homme> query = entityManager.createQuery("SELECT h FROM Homme h", Homme.class);
        return query.getResultList();
    }

    @Override
    public Homme findById(int id) {
        // Utiliser une requête JPQL JOIN FETCH pour charger les mariages 
        // afin d'éviter les LazyInitializationException dans displayMariages.
        try {
            return entityManager.createQuery(
                "SELECT h FROM Homme h LEFT JOIN FETCH h.mariages WHERE h.id = :id", Homme.class)
                .setParameter("id", id)
                .getSingleResult();
        } catch (NoResultException e) {
            return null; // Retourne null si aucun homme trouvé
        }
    }
    
    // --- Méthodes spécifiques de l'exercice ---

    // Méthode spécifique 1 : Afficher les épouses d'un homme entre deux dates
    public List<Femme> findEpousesBetweenDates(int hommeId, Date dateDebut, Date dateFin) {
        String jpql = "SELECT m.femme FROM Mariage m " +
                      "WHERE m.homme.id = :hommeId " +
                      "AND m.dateDebut >= :dateDebut " +
                      "AND (m.dateFin <= :dateFin OR m.dateFin IS NULL)"; 
        
        return entityManager.createQuery(jpql, Femme.class)
                .setParameter("hommeId", hommeId)
                .setParameter("dateDebut", dateDebut, TemporalType.DATE)
                .setParameter("dateFin", dateFin, TemporalType.DATE)
                .getResultList();
    }
    
    // Méthode spécifique 2 : Compter les hommes mariés à quatre femmes (API Criteria)
    // NOTE: L'import 'org.hibernate.criterion.CriteriaQuery' a été remplacé par 'javax.persistence.criteria.CriteriaQuery'
    public long countHommesMarriesToFourWomenBetweenDates(Date dateDebut, Date dateFin) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        
        // 1. Définir la requête qui retourne les Homme distincts qui satisfont la condition
        CriteriaQuery<Homme> hCq = cb.createQuery(Homme.class);
        Root<Mariage> hMariageRoot = hCq.from(Mariage.class);
        
        // La requête sélectionne les Hommes distincts
        hCq.select(hMariageRoot.get("homme")).distinct(true)
           .where(cb.and(
                       // Le mariage a commencé avant ou pendant la date de fin
                       cb.lessThanOrEqualTo(hMariageRoot.get("dateDebut"), dateFin),
                       // ET le mariage s'est terminé après ou pendant la date de début, OU il est encore en cours
                       cb.or(
                           cb.isNull(hMariageRoot.get("dateFin")),
                           cb.greaterThanOrEqualTo(hMariageRoot.get("dateFin"), dateDebut)
                       )
           ))
           // Groupe par Homme
           .groupBy(hMariageRoot.get("homme"))
           // Condition de HAVING: Compter le nombre de Femmes distinctes (mariages)
           .having(cb.equal(cb.countDistinct(hMariageRoot.get("femme")), 4L));
           
        // 2. Exécuter la requête et compter le nombre de résultats (qui sont les Hommes distincts)
        return entityManager.createQuery(hCq).getResultList().size();
    }
    
    // Méthode spécifique 3 : Afficher les mariages d'un homme (détails)
    public void displayMariages(int hommeId) {
        // Utilisation de findById pour s'assurer que les mariages sont chargés (grâce au JOIN FETCH dans findById)
        Homme homme = findById(hommeId); 
        
        if (homme == null) {
            System.out.println("Homme non trouvé.");
            return;
        }

        System.out.println("Nom : " + homme.getPrenom() + " " + homme.getNom());
        
        List<Mariage> mariages = homme.getMariages(); 
        
        // Tri optionnel pour un affichage plus propre (par date de début)
        mariages.sort(Comparator.comparing(Mariage::getDateDebut));
        
        System.out.println("\nMariages En Cours :");
        int enCoursCount = 0;

        // Affichage des mariages en cours (DateFin == null)
        for (Mariage m : mariages) {
            if (m.getDateFin() == null) {
                enCoursCount++;
                System.out.printf("%d. Femme : %s %s   Date Début : %s    Nbr Enfants : %d\n",
                    enCoursCount, 
                    m.getFemme().getPrenom(), m.getFemme().getNom(),
                    new SimpleDateFormat("dd/MM/yyyy").format(m.getDateDebut()),
                    m.getNbrEnfant());
            }
        }
        if (enCoursCount == 0) System.out.println("Aucun.");
        
        System.out.println("\nMariages échoués :");
        int echouesCount = 0;
        
        // Affichage des mariages échoués (DateFin != null)
        for (Mariage m : mariages) {
            if (m.getDateFin() != null) {
                echouesCount++;
                System.out.printf("%d. Femme : %s %s  Date Début : %s    Date Fin : %s    Nbr Enfants : %d\n",
                    echouesCount, 
                    m.getFemme().getPrenom(), m.getFemme().getNom(),
                    new SimpleDateFormat("dd/MM/yyyy").format(m.getDateDebut()),
                    new SimpleDateFormat("dd/MM/yyyy").format(m.getDateFin()),
                    m.getNbrEnfant());
            }
        }
        if (echouesCount == 0) System.out.println("Aucun.");
    }
}