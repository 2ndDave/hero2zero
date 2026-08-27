package de.iu.hero2zero.service;

import de.iu.hero2zero.entity.Co2DataRecord;
import de.iu.hero2zero.entity.User;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.util.List;

@ApplicationScoped
public class Co2DataService {

    @PersistenceContext(unitName = "hero2zeroPU")
    private EntityManager em;

    @Transactional
    public void ensureTablesExist() {
        try {
            em.createNativeQuery("CREATE TABLE IF NOT EXISTS users (id BIGINT AUTO_INCREMENT PRIMARY KEY, username VARCHAR(255), passwordHash VARCHAR(255), role VARCHAR(50));").executeUpdate();
            em.createNativeQuery("CREATE TABLE IF NOT EXISTS co2_data_records (id BIGINT AUTO_INCREMENT PRIMARY KEY, countryName VARCHAR(255), countryCode VARCHAR(10), \"YEAR\" INT, co2EmissionKt DOUBLE, user_id BIGINT, FOREIGN KEY (user_id) REFERENCES users(id));").executeUpdate();
        } catch (Exception e) {
            // Ignorieren falls Tabellen schon da sind
        }
    }

    @Transactional
    public void saveRecord(Co2DataRecord record) {
        ensureTablesExist();
        if (record.getCreatedBy() != null) {
            User managedUser = em.merge(record.getCreatedBy());
            record.setCreatedBy(managedUser);
        }
        em.persist(record);
    }

    @Transactional
    public List<Co2DataRecord> searchByCountry(String query) {
        ensureTablesExist();
        if (query == null || query.trim().isEmpty()) {
            return List.of();
        }
        return em.createQuery("SELECT c FROM Co2DataRecord c WHERE LOWER(c.countryName) LIKE LOWER(:q) OR LOWER(c.countryCode) LIKE LOWER(:q)", Co2DataRecord.class)
                 .setParameter("q", "%" + query.trim() + "%")
                 .getResultList();
    }

    @Transactional
    public Co2DataRecord getLatestRecord(String countryQuery) {
        List<Co2DataRecord> results = searchByCountry(countryQuery);
        if (results == null || results.isEmpty()) {
            return null;
        }
        return results.stream()
                      .max((r1, r2) -> Integer.compare(r1.getYear(), r2.getYear()))
                      .orElse(results.get(0));
    }
}