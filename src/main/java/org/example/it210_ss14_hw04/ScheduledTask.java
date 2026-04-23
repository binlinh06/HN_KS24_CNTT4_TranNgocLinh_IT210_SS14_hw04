package org.example.it210_ss14_hw04;

import jakarta.websocket.Session;

public class ScheduledTask {
    public void releaseExpiredOrders() {
        Session session = HibernateUtils.getSessionFactory().openSession();
        Transaction tx = null;

        try {
            tx = session.beginTransaction();

            List<Order> orders = session.createQuery(
                    "FROM Order WHERE status = 'PENDING' AND expireTime < :now",
                    Order.class
            ).setParameter("now", System.currentTimeMillis()).list();

            for (Order order : orders) {

                Product product = session.get(
                        Product.class,
                        order.getProductId(),
                        LockMode.PESSIMISTIC_WRITE
                );

                if (product != null) {
                    product.setStock(product.getStock() + order.getQuantity());
                    session.update(product);
                }

                order.setStatus("CANCELLED");
                session.update(order);
            }

            tx.commit();

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.out.println("Job lỗi: " + e.getMessage());
        } finally {
            session.close();
        }
    }
}
