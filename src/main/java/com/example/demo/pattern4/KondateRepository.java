package com.example.demo.pattern4;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface KondateRepository extends JpaRepository<KondateEntity, Integer> {
	
	public List<KondateEntity> findByDateBetween(LocalDate since, LocalDate until);
	
}
