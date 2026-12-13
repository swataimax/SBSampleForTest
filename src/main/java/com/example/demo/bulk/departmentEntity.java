package com.example.demo.bulk;

import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Data;

@Entity
@Table(name = "department")
@Data
public class departmentEntity {
	@Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column
    private Integer id; // ID
	
	@Column(length = 20, nullable = false)
	@NotBlank
	@Size(max = 20)
	private String name;
	
	@Transient
	List<String> users;
	
}
