package com.example.demo.pattern42;

import java.util.List;

import lombok.Data;

@Data
public class Cell {
	
	private String dateString;		// 2025-12-01
	
	private String calendarString;	// 12/1
	
	private List<Book> books;		// bookのリスト
	
	private int count;				// bookの数
	
	private int inThisMonth;		// 0：当月,+1：翌月,-1：先月
	
	private int hasPlan;			// planがあるか
	
	private Integer planId;				// planのID
	
}
