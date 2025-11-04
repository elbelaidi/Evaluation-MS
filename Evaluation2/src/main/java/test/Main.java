package test;


import java.util.Date;
import classes.*;

import service.*;


public class Main {
    public static void main(String[] args) {
        // Services
        EmployeService employeService = new EmployeService();
        ProjetService projetService = new ProjetService();
        TacheService tacheService = new TacheService();

        // Création des employés
        Employe employe1 = new Employe("elbelaidi", "saad", "06xxxxxxxx");
        Employe employe2 = new Employe("touzani", "rachid", "07xxxxxxxx");
        employeService.create(employe1);
        employeService.create(employe2);

        // Création du projet
        Projet projet = new Projet("Gestion de stock", new Date(), new Date());
        projet.setChefDeProjet(employe1);
        projetService.create(projet);

        // Création des tâches
        Tache tache1 = new Tache("Analyse", new Date(), new Date(), 500, projet);
        Tache tache2 = new Tache("Conception", new Date(), new Date(), 2000, projet);
        Tache tache3 = new Tache("Développement", new Date(), new Date(), 3000, projet);
        tacheService.create(tache1);
        tacheService.create(tache2);
        tacheService.create(tache3);

        // Affichage des détails du projet
        System.out.println("Projet : " + projet.getNom());
        System.out.println("Chef de projet : " + projet.getChefDeProjet().getNom());
        System.out.println("Tâches planifiées :");
        for (Tache tache : projetService.getTachesPlanifiees(projet)) {
            System.out.println("  - " + tache.getNom());
        }

        // Affichage des tâches dont le prix > 1000 DH
        System.out.println("\nTâches avec un prix > 1000 DH :");
        for (Tache tache : tacheService.getTachesPlusChers()) {
            System.out.println("  - " + tache.getNom() + " (" + tache.getPrix() + " DH)");
        }
    }
}
