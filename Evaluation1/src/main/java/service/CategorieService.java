package service;

import classes.Categorie;
import dao.IDao;
import util.HibernateUtil;
import org.hibernate.Session;
import java.util.List;

public class CategorieService implements IDao<Categorie> {

    @Override
    public boolean create(Categorie o) {
        Session s = HibernateUtil.getSessionFactory().openSession();
        s.beginTransaction();
        s.save(o);
        s.getTransaction().commit();
        s.close();
        return true;
    }

    @Override
    public boolean update(Categorie o) {
        Session s = HibernateUtil.getSessionFactory().openSession();
        s.beginTransaction();
        s.update(o);
        s.getTransaction().commit();
        s.close();
        return true;
    }

    @Override
    public boolean delete(Categorie o) {
        Session s = HibernateUtil.getSessionFactory().openSession();
        s.beginTransaction();
        s.delete(o);
        s.getTransaction().commit();
        s.close();
        return true;
    }

    @Override
    public Categorie findById(int id) {
        Session s = HibernateUtil.getSessionFactory().openSession();
        Categorie c = s.get(Categorie.class, id);
        s.close();
        return c;
    }

    @Override
    public List<Categorie> findAll() {
        Session s = HibernateUtil.getSessionFactory().openSession();
        List<Categorie> categories = s.createQuery("from Categorie").list();
        s.close();
        return categories;
    }
}