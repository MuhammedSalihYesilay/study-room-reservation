package edu.mcbu.srr.infrastructure;

import edu.mcbu.srr.domain.ResourceType;
import edu.mcbu.srr.domain.Role;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * SRR-33: loads the fixed list of study rooms and laboratories (Q12: a fixed list is
 * enough for the MVP) and synthetic users for every role when the application starts.
 * <p>
 * Only rows whose id is missing are inserted, so a restart or a new release keeps the
 * existing rows and their reservations. All names are synthetic; there are no real
 * people or credentials. The number of rooms and users is a team choice for the demo
 * and the tests, not a client rule.
 */
@Component
public class SeedData implements ApplicationRunner {

    static final List<ResourceEntity> RESOURCES = List.of(
            new ResourceEntity(1L, "Study Room 1", ResourceType.STUDY_ROOM),
            new ResourceEntity(2L, "Study Room 2", ResourceType.STUDY_ROOM),
            new ResourceEntity(3L, "Study Room 3", ResourceType.STUDY_ROOM),
            new ResourceEntity(4L, "Laboratory 1", ResourceType.LABORATORY),
            new ResourceEntity(5L, "Laboratory 2", ResourceType.LABORATORY));

    static final List<UserEntity> USERS = List.of(
            new UserEntity(1L, "Administrator", Role.ADMINISTRATOR),
            new UserEntity(2L, "Academic Staff 1", Role.ACADEMIC_STAFF),
            new UserEntity(3L, "Academic Staff 2", Role.ACADEMIC_STAFF),
            new UserEntity(4L, "Student 1", Role.STUDENT),
            new UserEntity(5L, "Student 2", Role.STUDENT),
            new UserEntity(6L, "Student 3", Role.STUDENT),
            new UserEntity(7L, "Student 4", Role.STUDENT),
            new UserEntity(8L, "Student 5", Role.STUDENT));

    private final ResourceJpaRepository resources;
    private final UserJpaRepository users;

    public SeedData(ResourceJpaRepository resources, UserJpaRepository users) {
        this.resources = resources;
        this.users = users;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        RESOURCES.stream()
                .filter(resource -> !resources.existsById(resource.getId()))
                .forEach(resources::save);
        USERS.stream()
                .filter(user -> !users.existsById(user.getId()))
                .forEach(users::save);
    }
}
