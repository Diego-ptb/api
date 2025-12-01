package com.skintrades.api.domain.repository;

import com.skintrades.api.domain.Agent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface AgentRepository extends JpaRepository<Agent, String>, JpaSpecificationExecutor<Agent> {
    org.springframework.data.domain.Page<Agent> findByNameContainingIgnoreCase(String name,
            org.springframework.data.domain.Pageable pageable);
}
