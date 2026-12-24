package edu.mcbu.srr.infrastructure;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.mcbu.srr.domain.ResourceType;
import edu.mcbu.srr.domain.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * SRR-33: when the application starts, the fixed list of study rooms and laboratories
 * (Q12: a fixed list is enough for the MVP) and synthetic users for every role are in
 * the database, so reservations can be made without any manual setup.
 */
@SpringBootTest
@ActiveProfiles("test")
class SeedDataTest {

    @Autowired
    private ResourceJpaRepository resources;

    @Autowired
    private UserJpaRepository users;

    @Test
    void startsWithStudyRoomsLaboratoriesAndAUserForEveryRole() {
        assertAll(
                () -> assertTrue(hasResource(ResourceType.STUDY_ROOM), "a study room is seeded"),
                () -> assertTrue(hasResource(ResourceType.LABORATORY), "a laboratory is seeded"),
                () -> assertTrue(hasUser(Role.STUDENT), "a student is seeded"),
                () -> assertTrue(hasUser(Role.ACADEMIC_STAFF), "an academic staff member is seeded"),
                () -> assertTrue(hasUser(Role.ADMINISTRATOR), "an administrator is seeded"));
    }

    private boolean hasResource(ResourceType type) {
        return resources.findAll().stream().anyMatch(resource -> resource.getType() == type);
    }

    private boolean hasUser(Role role) {
        return users.findAll().stream().anyMatch(user -> user.getRole() == role);
    }
}
