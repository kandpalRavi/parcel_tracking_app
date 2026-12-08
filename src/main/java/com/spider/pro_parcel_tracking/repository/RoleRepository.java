package com.spider.pro_parcel_tracking.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.spider.pro_parcel_tracking.entity.Role;

public interface RoleRepository extends JpaRepository<Role,Integer> {

	Optional<Role> findByName(String roleName);
}
