package com.example.demo.pattern42;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface BookRepository extends JpaRepository<Book, Integer> {
	public List<Book> findByIdIn(List<Integer> ids);
	
}
