package com.example.demo.pattern42;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PlanRepository extends JpaRepository<Plan, Integer> {
	public List<Plan> findByDateString(String dateString);
	
}
