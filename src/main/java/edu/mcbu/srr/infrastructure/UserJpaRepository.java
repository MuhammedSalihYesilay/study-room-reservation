package edu.mcbu.srr.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data repository for users (SRR-33). */
public interface UserJpaRepository extends JpaRepository<UserEntity, Long> {
}
