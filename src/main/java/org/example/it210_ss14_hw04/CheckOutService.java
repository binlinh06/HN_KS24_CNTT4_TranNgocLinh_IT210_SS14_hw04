package org.example.it210_ss14_hw04;

import jakarta.websocket.Session;

public class CheckOutService {
    public void checkout(Long productId, int quantity) {
        Session session = HibernateUtils.getSessionFactory().openSession();
        Transaction tx = null;

        try {
            tx = session.beginTransaction();

            Product product = session.get(
                    Product.class,
                    productId,
                    LockMode.PESSIMISTIC_WRITE
            );

            if (product == null) throw new Exception("Sản phẩm không tồn tại!");
            if (product.getStock() < quantity) throw new Exception("Hết hàng!");

            // Trừ kho
            product.setStock(product.getStock() - quantity);
            session.update(product);

            // Tạo order pending
            Order order = new Order();
            order.setProductId(productId);
            order.setQuantity(quantity);
            order.setStatus("PENDING");
            order.setExpireTime(System.currentTimeMillis() + 15 * 60 * 1000);

            session.save(order);

            tx.commit();

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.out.println("Lỗi: " + e.getMessage());
        } finally {
            session.close();
        }
    }
}
