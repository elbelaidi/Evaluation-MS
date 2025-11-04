package test;


import service.*;
import classes.*;

import java.text.SimpleDateFormat;
import java.util.Date;

public class TestMain {
    public static void main(String[] args) throws Exception {

        CategorieService cs = new CategorieService();
        ProduitService ps = new ProduitService();
        CommandeService cms = new CommandeService();
        LigneCommandeService lcs = new LigneCommandeService();

        // ---------- 1) Ajout des catégories ----------
        Categorie c1 = new Categorie();
        c1.setCode("CAT01");
        c1.setLibelle("Informatique");
        cs.create(c1);

        Categorie c2 = new Categorie();
        c2.setCode("CAT02");
        c2.setLibelle("Électroménager");
        cs.create(c2);

        // ---------- 2) Ajout des produits ----------
        Produit p1 = new Produit();
        p1.setReference("ES12");
        p1.setPrix(120);
        p1.setCategorie(c1);
        ps.create(p1);

        Produit p2 = new Produit();
        p2.setReference("ZR85");
        p2.setPrix(100);
        p2.setCategorie(c1);
        ps.create(p2);

        Produit p3 = new Produit();
        p3.setReference("EE85");
        p3.setPrix(200);
        p3.setCategorie(c1);
        ps.create(p3);

        // ---------- 3) Ajout d'une commande ----------
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Commande cmd = new Commande();
        cmd.setDate(sdf.parse("2013-03-14"));
        cms.create(cmd);

        // ---------- 4) Ajout des lignes de commande ----------
        LigneCommandeProduit l1 = new LigneCommandeProduit();
        l1.setProduit(p1);
        l1.setCommande(cmd);
        l1.setQuantite(7);
        lcs.create(l1);

        LigneCommandeProduit l2 = new LigneCommandeProduit();
        l2.setProduit(p2);
        l2.setCommande(cmd);
        l2.setQuantite(14);
        lcs.create(l2);

        LigneCommandeProduit l3 = new LigneCommandeProduit();
        l3.setProduit(p3);
        l3.setCommande(cmd);
        l3.setQuantite(5);
        lcs.create(l3);

        // ---------- 5) Tests d’affichage ----------

        System.out.println("\n=== Liste des produits ===");
        ps.findAll().forEach(p -> System.out.println(p.getReference() + " - " + p.getPrix() + " DH"));


        System.out.println("\n=== Produits de la catégorie Informatique ===");
        ps.findByCategorie(c1.getId()).forEach(p -> System.out.println(p.getReference()));


        System.out.println("\n=== Produits commandés dans la commande N°" + cmd.getId() + " ===");
        System.out.println("Commande : " + cmd.getId() + "     Date : " + sdf.format(cmd.getDate()));
        System.out.println("Référence\tPrix\tQuantité");
        ps.produitParCommande(cmd.getId()).forEach(o -> {
            System.out.println(o[0] + "\t" + o[1] + " DH\t" + o[2]);
        });

        System.out.println("\n=== Produits commandés entre deux dates ===");
        ps.produitsEntreDates(sdf.parse("2013-01-01"), sdf.parse("2013-12-31"))
                .forEach(o -> System.out.println(o[0] + " - " + o[1] + " DH - Qte: " + o[2]));

        System.out.println("\n=== Produits dont le prix > 100 DH (Requête nommée) ===");
        ps.prixSup100().forEach(p -> System.out.println(p.getReference() + " - " + p.getPrix() + " DH"));
    }
}
