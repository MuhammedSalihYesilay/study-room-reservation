package edu.mcbu.srr.infrastructure;

import edu.mcbu.srr.domain.ResourceType;
import edu.mcbu.srr.domain.Role;

/**
 * SRR-33: test helper that stores the study rooms and students a test books with.
 * {@code ReservationService.book} rejects ids that are not in the database, so tests
 * that use their own ids store them first. Rows that already exist are left unchanged.
 */
public final class DirectoryFixtures {

    private DirectoryFixtures() {
    }

    public static void studyRooms(ResourceJpaRepository resources, long... ids) {
        for (long id : ids) {
            if (!resources.existsById(id)) {
                resources.saveAndFlush(new ResourceEntity(id, "Test Study Room " + id, ResourceType.STUDY_ROOM));
            }
        }
    }

    public static void students(UserJpaRepository users, long... ids) {
        for (long id : ids) {
            if (!users.existsById(id)) {
                users.saveAndFlush(new UserEntity(id, "Test Student " + id, Role.STUDENT));
            }
        }
    }
}
