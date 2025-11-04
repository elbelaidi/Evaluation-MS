package service;

import classes.Produit;
import dao.IDao;
import util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.Date;
import java.util.List;

public class ProduitService implements IDao<Produit> {

    @Override
    public boolean create(Produit o) {
        Session s = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = s.beginTransaction();
        s.save(o);
        tx.commit();
        s.close();
        return true;
    }

    @Override
    public boolean update(Produit o) {
        Session s = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = s.beginTransaction();
        s.update(o);
        tx.commit();
        s.close();
        return true;
    }

    @Override
    public boolean delete(Produit o) {
        Session s = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = s.beginTransaction();
        s.delete(o);
        tx.commit();
        s.close();
        return true;
    }

    @Override
    public Produit findById(int id) {
        Session s = HibernateUtil.getSessionFactory().openSession();
        Produit p = s.get(Produit.class, id);
        s.close();
        return p;
    }

    @Override
    public List<Produit> findAll() {
        Session s = HibernateUtil.getSessionFactory().openSession();
        List<Produit> produits = s.createQuery("from Produit").list();
        s.close();
        return produits;
    }

    // Produits par catégorie
    public List<Produit> findByCategorie(int idCat) {
        Session s = HibernateUtil.getSessionFactory().openSession();
        return s.createQuery("FROM Produit p WHERE p.categorie.id = :idC")
                .setParameter("idC", idCat).list();
    }

    //Produits commandés entre deux dates
    public List<Object[]> produitsEntreDates(Date d1, Date d2) {
        Session s = HibernateUtil.getSessionFactory().openSession();
        return s.createQuery("SELECT p.reference, p.prix, l.quantite "
                + "FROM LigneCommandeProduit l JOIN l.produit p JOIN l.commande c "
                + "WHERE c.date BETWEEN :d1 AND :d2")
                .setParameter("d1", d1).setParameter("d2", d2).list();
    }

    //Produits d’une commande donnée
    public List<Object[]> produitParCommande(int idCmd) {
        Session s = HibernateUtil.getSessionFactory().openSession();
        return s.createQuery("SELECT p.reference, p.prix, l.quantite "
                + "FROM LigneCommandeProduit l JOIN l.produit p "
                + "WHERE l.commande.id = :id")
                .setParameter("id", idCmd).list();
    }

    //Produits avec prix > 100 (requête nommée)
    public List<Produit> prixSup100() {
        Session s = HibernateUtil.getSessionFactory().openSession();
        return s.createNamedQuery("Produit.findPrixSup100", Produit.class).list();
    }
}
