package service;

import java.util.List;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import classes.Employe;
import classes.Projet;
import classes.Tache;
import dao.IDao;
import util.HibernateUtil;

public class EmployeService implements IDao<Employe> {

    private <T> List<T> executeQuery(String hql, String paramName, Object paramValue, Class<T> clazz) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<T> query = session.createQuery(hql, clazz);
            if (paramName != null && paramValue != null) {
                query.setParameter(paramName, paramValue);
            }
            return query.list();
        }
    }

    private boolean executeInsideTransaction(EntityOperation operation) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            operation.execute(session);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return false;
        }
    }

    @FunctionalInterface
    private interface EntityOperation {
        void execute(Session session);
    }

    @Override
    public boolean create(Employe employe) {
        return executeInsideTransaction(session -> session.save(employe));
    }

    @Override
    public boolean update(Employe employe) {
        return executeInsideTransaction(session -> session.update(employe));
    }

    @Override
    public boolean delete(Employe employe) {
        return executeInsideTransaction(session -> session.delete(employe));
    }

    @Override
    public Employe findById(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Employe.class, id);
        }
    }

    @Override
    public List<Employe> findAll() {
        return executeQuery("from Employe", null, null, Employe.class);
    }

    public List<Tache> getTachesRealisees(Employe employe) {
        return executeQuery(
            "select et.tache from EmployeTache et where et.employe = :employe",
            "employe",
            employe,
            Tache.class
        );
    }

    public List<Projet> getProjetsGeres(Employe employe) {
        return executeQuery(
            "from Projet p where p.chefDeProjet = :employe",
            "employe",
            employe,
            Projet.class
        );
    }
}
