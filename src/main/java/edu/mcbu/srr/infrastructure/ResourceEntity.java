package edu.mcbu.srr.infrastructure;

import edu.mcbu.srr.domain.ResourceType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Database row for a reservable study room or laboratory (SRR-33).
 * <p>
 * The id is assigned, not generated, so the fixed list of resources (Q12: a fixed
 * list is enough for the MVP) keeps the same ids in every environment.
 * {@link ReservationEntity#getResourceId()} refers to this id.
 */
@Entity
@Table(name = "resource")
public class ResourceEntity {

    @Id
    private Long id;

    private String name;

    @Enumerated(EnumType.STRING)
    private ResourceType type;

    /** Required by JPA. */
    protected ResourceEntity() {
    }

    public ResourceEntity(Long id, String name, ResourceType type) {
        this.id = id;
        this.name = name;
        this.type = type;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public ResourceType getType() {
        return type;
    }
}
