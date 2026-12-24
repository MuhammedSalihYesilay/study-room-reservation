package edu.mcbu.srr.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data repository for study rooms and laboratories (SRR-33). */
public interface ResourceJpaRepository extends JpaRepository<ResourceEntity, Long> {
}
