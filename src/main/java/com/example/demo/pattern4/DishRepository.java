package com.example.demo.pattern4;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DishRepository extends JpaRepository<DishEntity, Integer> {
	
}
