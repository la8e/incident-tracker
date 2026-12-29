package com.itrack.incidenttracker.support;

import org.springframework.jdbc.core.JdbcTemplate;

import java.util.UUID;

public final class TestUsers {

    private TestUsers() {}

    public static long insertUser(JdbcTemplate jdbc, String role) {
        return insertUser(jdbc, UUID.randomUUID() + "@test.com", role);
    }

    public static Long insertUser(JdbcTemplate jdbc, String email, String role) {
        return jdbc.queryForObject("""
                INSERT INTO users (name, email, password_hash, role)
                VALUES ('name', ?, 'pass', ?) RETURNING id
                """, Long.class, email, role);
    }
}
