package com.redcy.webdev2.runner;

import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.redcy.webdev2.model.User;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Component
public class EntityLifecycleRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(EntityLifecycleRunner.class);

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    @Transactional
    public void run(String... args) {
        Long existing = entityManager
                .createQuery("SELECT COUNT(u) FROM User u WHERE u.username = :username", Long.class)
                .setParameter("username", "redcy_user")
                .getSingleResult();
        if (existing > 0) {
            return;
        }

        log.info("=== Lab 7 Task 3: JPA Entity Lifecycle Demonstration ===");

        // 1. Transient state: new User instance not yet tracked by JPA
        User user = new User("redcy_user", "original@example.com", LocalDateTime.now());
        log.info("[1 - TRANSIENT] Created User (managed={}): {}", entityManager.contains(user), user);

        // 2. Managed state: persist attaches the entity and inserts into app_users
        entityManager.persist(user);
        entityManager.flush();
        log.info("[2 - MANAGED]   Persisted User (managed={}): {}", entityManager.contains(user), user);

        // 3. Detached state: remove the entity from the persistence context
        entityManager.detach(user);
        log.info("[3 - DETACHED]  Detached User (managed={}): {}", entityManager.contains(user), user);

        // 4. Modify the detached entity's email in memory
        user.setEmail("modified-while-detached@example.com");
        log.info("[4 - MODIFIED]  Detached Java object email changed to: {}", user.getEmail());

        // 5. Do NOT call entityManager.merge(user); verify the DB still holds the original email
        User fromDatabase = entityManager.find(User.class, user.getId());
        log.info("[5 - NOT MERGED] Java object email : {}", user.getEmail());
        log.info("[5 - NOT MERGED] Database email    : {}", fromDatabase.getEmail());
        log.info("[5 - NOT MERGED] Detached change saved to DB? {}", user.getEmail().equals(fromDatabase.getEmail()));
        log.info("========================================================");
    }
}
