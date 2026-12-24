package edu.mcbu.srr.infrastructure;

import edu.mcbu.srr.domain.Role;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Database row for a user who requests reservations (SRR-33).
 * <p>
 * The id is assigned, not generated, so the seeded users keep the same ids in every
 * environment. {@link ReservationEntity#getOwnerId()} refers to this id. The table is
 * called {@code app_user} because {@code user} is a reserved word in PostgreSQL and H2.
 * There is no login yet: the role is read from this row, not sent by the client.
 */
@Entity
@Table(name = "app_user")
public class UserEntity {

    @Id
    private Long id;

    private String name;

    @Enumerated(EnumType.STRING)
    private Role role;

    /** Required by JPA. */
    protected UserEntity() {
    }

    public UserEntity(Long id, String name, Role role) {
        this.id = id;
        this.name = name;
        this.role = role;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Role getRole() {
        return role;
    }
}
