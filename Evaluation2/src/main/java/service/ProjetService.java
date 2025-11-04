package service;

import java.util.List;
import classes.Projet;
import classes.Tache;
import dao.IDao;
import util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

public class ProjetService implements IDao<Projet> {

    @FunctionalInterface
    private interface EntityOperation {
        void execute(Session session);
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

    private <T> List<T> executeQuery(String hql, String paramName, Object paramValue, Class<T> clazz) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<T> query = session.createQuery(hql, clazz);
            if (paramName != null) {
                query.setParameter(paramName, paramValue);
            }
            return query.list();
        }
    }

    @Override
    public boolean create(Projet projet) {
        return executeInsideTransaction(session -> session.save(projet));
    }

    @Override
    public boolean update(Projet projet) {
        return executeInsideTransaction(session -> session.update(projet));
    }

    @Override
    public boolean delete(Projet projet) {
        return executeInsideTransaction(session -> session.delete(projet));
    }

    @Override
    public Projet findById(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Projet.class, id);
        }
    }

    @Override
    public List<Projet> findAll() {
        return executeQuery("from Projet", null, null, Projet.class);
    }

    public List<Tache> getTachesPlanifiees(Projet projet) {
        return executeQuery("from Tache t where t.projet = :projet", "projet", projet, Tache.class);
    }

    public List<Tache> getTachesRealisees(Projet projet) {
        return executeQuery(
            "from Tache t where t.projet = :projet and t.dateFin is not null",
            "projet",
            projet,
            Tache.class
        );
    }
}
