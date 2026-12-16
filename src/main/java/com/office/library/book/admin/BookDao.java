package com.office.library.book.admin;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class BookDao {

	final private String CLASS_NAME = "[BookDao] ";
	
	final private JdbcTemplate jdbcTemplate;
	
	public BookDao(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
		
	}
	
}
