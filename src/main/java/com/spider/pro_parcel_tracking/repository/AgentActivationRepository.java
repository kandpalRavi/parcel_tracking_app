package com.spider.pro_parcel_tracking.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.spider.pro_parcel_tracking.entity.AgentActivation;

import jakarta.persistence.LockModeType;

public interface AgentActivationRepository extends JpaRepository<AgentActivation, Integer> {

	Optional<AgentActivation> findByAgent_Id(Integer agentId);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select activation from AgentActivation activation "
			+ "where activation.tokenHash = :tokenHash and activation.usedAt is null")
	Optional<AgentActivation> findUnusedByTokenHashForUpdate(@Param("tokenHash") String tokenHash);
}
