package klh.edu.Lab2HibernateCRUD;

import java.util.List;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.hibernate.query.Query;

public class App {

    public static void main(String[] args) {

        SessionFactory factory = new Configuration()
                .configure()
                .addAnnotatedClass(Product.class)
                .buildSessionFactory();

        // ---------- INSERT DATA ----------
        Session session = factory.openSession();
        Transaction tx = session.beginTransaction();

        session.persist(new Product(1, "Laptop", "Electronics", 45000, 10));
        session.persist(new Product(2, "Phone", "Electronics", 15000, 25));
        session.persist(new Product(3, "Chair", "Furniture", 1200, 50));
        session.persist(new Product(4, "Desk", "Furniture", 3500, 15));
        session.persist(new Product(5, "Mouse", "Electronics", 800, 100));
        session.persist(new Product(6, "Bottle", "Kitchen", 500, 0));

        tx.commit();
        session.close();

        // ---------- HQL OPERATIONS ----------
        Session session2 = factory.openSession();
        Transaction tx2 = session2.beginTransaction();

        // Task 3: Sort by price ASC
        System.out.println("\n--- Price Ascending ---");
        session2.createQuery("FROM Product ORDER BY price ASC", Product.class)
                .list()
                .forEach(p -> System.out.println(p.getName() + " - " + p.getPrice()));

        // Task 5: Pagination
        System.out.println("\n--- Pagination: First 3 Products ---");
        Query<Product> pageQuery =
                session2.createQuery("FROM Product", Product.class);
        pageQuery.setFirstResult(0);
        pageQuery.setMaxResults(3);

        pageQuery.list()
                .forEach(p -> System.out.println(p.getName()));

        // Task 6: Aggregate Functions
        Long totalCount = session2
                .createQuery("SELECT COUNT(p) FROM Product p", Long.class)
                .getSingleResult();

        Object[] minMax = session2
                .createQuery(
                        "SELECT MIN(price), MAX(price) FROM Product",
                        Object[].class)
                .getSingleResult();

        System.out.println("\n--- Aggregate Results ---");
        System.out.println("Total Products: " + totalCount);
        System.out.println("Min Price: " + minMax[0]);
        System.out.println("Max Price: " + minMax[1]);

        // Task 9: LIKE Pattern
        System.out.println("\n--- Names containing 'o' ---");
        session2.createQuery(
                        "FROM Product WHERE name LIKE '%o%'",
                        Product.class)
                .list()
                .forEach(p -> System.out.println(p.getName()));

        tx2.commit();
        session2.close();
        factory.close();
    }
}
