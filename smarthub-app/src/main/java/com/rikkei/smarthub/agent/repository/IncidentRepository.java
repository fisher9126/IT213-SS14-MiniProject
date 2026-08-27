package com.rikkei.smarthub.agent.repository;

import com.rikkei.smarthub.agent.model.Incident;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IncidentRepository extends JpaRepository<Incident, Long> {
}
