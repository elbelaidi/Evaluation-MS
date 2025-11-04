package service;


import java.util.Date;
import java.util.List;
import classes.Tache;
import dao.IDao;
import util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

public class TacheService implements IDao<Tache> {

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

    private <T> List<T> executeQuery(String hql, String param1Name, Object param1Value,
                                     String param2Name, Object param2Value, Class<T> clazz) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<T> query = session.createQuery(hql, clazz);
            if (param1Name != null) query.setParameter(param1Name, param1Value);
            if (param2Name != null) query.setParameter(param2Name, param2Value);
            return query.list();
        }
    }

    @Override
    public boolean create(Tache tache) {
        return executeInsideTransaction(session -> session.save(tache));
    }

    @Override
    public boolean update(Tache tache) {
        return executeInsideTransaction(session -> session.update(tache));
    }

    @Override
    public boolean delete(Tache tache) {
        return executeInsideTransaction(session -> session.delete(tache));
    }

    @Override
    public Tache findById(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Tache.class, id);
        }
    }

    @Override
    public List<Tache> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Tache", Tache.class).list();
        }
    }

    public List<Tache> getTachesPlusChers() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.getNamedQuery("tachesPlusChers").list();
        }
    }

    public List<Tache> getTachesEntreDates(Date debut, Date fin) {
        String hql = "from Tache t where t.dateDebut >= :debut and t.dateFin <= :fin";
        return executeQuery(hql, "debut", debut, "fin", fin, Tache.class);
    }
}

