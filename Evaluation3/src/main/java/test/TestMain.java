package test;
import java.util.Date;
import java.util.List;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import Beans.*;
import service.*;

@Component
public class TestMain{

    @Autowired
    private HommeService hommeService;
    @Autowired
    private FemmeService femmeService;
    @Autowired
    private MariageService mariageService; // Même structure que les autres

    @Transactional
    public void run(String... args) throws Exception {
        // --- 1. Créer 10 femmes et 5 hommes ---
        // (Code de création des entités avec dates et noms variés)

        // Exemple:
        Femme f1 = femmeService.create(new Femme("RAMI", "SALIMA", parseDate("01/01/1970")));
        Homme h1 = hommeService.create(new Homme("SAFI", "SAID", parseDate("01/01/1965")));
        // ... (créer 9 autres femmes et 4 autres hommes)

        
        mariageService.create(new Mariage( parseDate("03/09/1990"), null, 4, h1, f1));
        
        // --- 2. Afficher la liste des femmes ---
        System.out.println("\nListe des femmes :");
        femmeService.findAll().forEach(f -> System.out.println(f.getPrenom() + " " + f.getNom()));

        // --- 3. Afficher la femme la plus âgée ---
        Femme oldest = femmeService.findOldestWoman();
        System.out.println("\nFemme la plus âgée : " + oldest.getPrenom() + " " + oldest.getNom());

        // --- 4. Afficher les épouses d’un homme donné ---
        Date dateStart = parseDate("01/01/1990");
        Date dateEnd = parseDate("01/01/2000");
        List<Femme> epouses = hommeService.findEpousesBetweenDates(h1.getId(), dateStart, dateEnd);
        System.out.println("\nÉpouses de " + h1.getPrenom() + " entre " + formatDate(dateStart) + " et " + formatDate(dateEnd) + " : " + epouses.size());
        
        // --- 5. Afficher le nombre d’enfants d’une femme entre deux dates ---
        long nbrEnfants = femmeService.countNbrEnfantsEntreDates(f1.getId(), parseDate("01/01/1980"), parseDate("01/01/2000"));
        System.out.println("\nNombre d'enfants pour " + f1.getPrenom() + " : " + nbrEnfants);

        // --- 6. Afficher les femmes mariées deux fois ou plus ---
        System.out.println("\nFemmes mariées deux fois ou plus :");
        femmeService.findMarriesTwoTimesOrMore().forEach(f -> System.out.println(f.getPrenom() + " " + f.getNom()));

        // --- 7. Afficher les hommes mariés à quatre femmes entre deux dates ---
        long nbrHommes = hommeService.countHommesMarriesToFourWomenBetweenDates(parseDate("01/01/1990"), parseDate("01/01/2010"));
        System.out.println("\nNombre d'hommes mariés à 4 femmes : " + nbrHommes);

        // --- 8. Afficher les mariages d’un homme avec tous les détails ---
        System.out.println("\nDétails des mariages de " + h1.getPrenom() + " :");
        hommeService.displayMariages(h1.getId());
    }
    
    // Méthodes utilitaires (à implémenter)
    private Date parseDate(String dateStr) { /* SimpleDateFormat */ return null; }
    private String formatDate(Date date) { /* SimpleDateFormat */ return ""; }
}
