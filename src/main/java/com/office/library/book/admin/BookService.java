package com.office.library.book.admin;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class BookService {

	final private String CLASS_NAME = "[BookService] ";
	
	final private BookDao bookDao;
	
	@Autowired
	public BookService(BookDao bookDao) {
		this.bookDao = bookDao;
		
	}
	
	
}
