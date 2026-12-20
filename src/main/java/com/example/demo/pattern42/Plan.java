package com.example.demo.pattern42;

import java.util.Date;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

import lombok.Data;

@Entity
@Table(name = "plan")
@Data
public class Plan {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	@Column
	private Integer id;
	
	@Column
	private Date date;
	
	@Column
	private String dateString;
	
	@Column
	private String memo;
	
	@Column
	private String bookIdsString;	// 書籍IDsカンマ区切り文字列
	
	@Transient
	private List<Integer> bookIds;	// 書籍IDのリスト
	
	@Transient
	private List<Book> books;		// 書籍のリスト
	
}

// 12/17am

