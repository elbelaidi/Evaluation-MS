package service;

import classes.LigneCommandeProduit;
import dao.IDao;
import util.HibernateUtil;
import org.hibernate.Session;
import java.util.List;

public class LigneCommandeService implements IDao<LigneCommandeProduit> {

    @Override
    public boolean create(LigneCommandeProduit o) {
        Session s = HibernateUtil.getSessionFactory().openSession();
        s.beginTransaction();
        s.save(o);
        s.getTransaction().commit();
        s.close();
        return true;
    }

    @Override
    public boolean update(LigneCommandeProduit o) {
        Session s = HibernateUtil.getSessionFactory().openSession();
        s.beginTransaction();
        s.update(o);
        s.getTransaction().commit();
        s.close();
        return true;
    }

    @Override
    public boolean delete(LigneCommandeProduit o) {
        Session s = HibernateUtil.getSessionFactory().openSession();
        s.beginTransaction();
        s.delete(o);
        s.getTransaction().commit();
        s.close();
        return true;
    }

    @Override
    public LigneCommandeProduit findById(int id) {
        Session s = HibernateUtil.getSessionFactory().openSession();
        LigneCommandeProduit lcp = s.get(LigneCommandeProduit.class, id);
        s.close();
        return lcp;
    }

    @Override
    public List<LigneCommandeProduit> findAll() {
        Session s = HibernateUtil.getSessionFactory().openSession();
        List<LigneCommandeProduit> lignes = s.createQuery("from LigneCommandeProduit").list();
        s.close();
        return lignes;
    }
}