package service;

import java.util.List;
import classes.EmployeTache;
import dao.IDao;
import util.HibernateUtil;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

public class EmployeTacheService implements IDao<EmployeTache> {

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

    private <T> List<T> executeQuery(String hql, Class<T> clazz) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<T> query = session.createQuery(hql, clazz);
            return query.list();
        }
    }

    @Override
    public boolean create(EmployeTache employeTache) {
        return executeInsideTransaction(session -> session.save(employeTache));
    }

    @Override
    public boolean update(EmployeTache employeTache) {
        return executeInsideTransaction(session -> session.update(employeTache));
    }

    @Override
    public boolean delete(EmployeTache employeTache) {
        return executeInsideTransaction(session -> session.delete(employeTache));
    }

    @Override
    public EmployeTache findById(int id) {
        // Not applicable for composite key
        return null;
    }

    @Override
    public List<EmployeTache> findAll() {
        return executeQuery("from EmployeTache", EmployeTache.class);
    }
}
