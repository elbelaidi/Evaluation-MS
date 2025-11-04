package service;

import classes.Commande;
import dao.IDao;
import util.HibernateUtil;
import org.hibernate.Session;
import java.util.List;

public class CommandeService implements IDao<Commande> {

    @Override
    public boolean create(Commande o) {
        Session s = HibernateUtil.getSessionFactory().openSession();
        s.beginTransaction();
        s.save(o);
        s.getTransaction().commit();
        s.close();
        return true;
    }

    @Override
    public boolean update(Commande o) {
        Session s = HibernateUtil.getSessionFactory().openSession();
        s.beginTransaction();
        s.update(o);
        s.getTransaction().commit();
        s.close();
        return true;
    }

    @Override
    public boolean delete(Commande o) {
        Session s = HibernateUtil.getSessionFactory().openSession();
        s.beginTransaction();
        s.delete(o);
        s.getTransaction().commit();
        s.close();
        return true;
    }

    @Override
    public Commande findById(int id) {
        Session s = HibernateUtil.getSessionFactory().openSession();
        Commande c = s.get(Commande.class, id);
        s.close();
        return c;
    }

    @Override
    public List<Commande> findAll() {
        Session s = HibernateUtil.getSessionFactory().openSession();
        List<Commande> commandes = s.createQuery("from Commande").list();
        s.close();
        return commandes;
    }
}