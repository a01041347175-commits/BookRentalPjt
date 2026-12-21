package com.office.library.book.admin;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.office.library.book.BookDto;

@Repository
public class BookDao {

	final private String CLASS_NAME = "[BookDao] ";
	
	final private JdbcTemplate jdbcTemplate;
	
	public BookDao(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
		
	}

	public boolean inISBN(String b_isbn) {
		System.out.println(CLASS_NAME.concat("inISBN()"));
		
		String sql = "select count(*) from tbl_book "
					+ "where b_isbn = ?";
		
		int result = jdbcTemplate.queryForObject(sql, Integer.class, b_isbn);
		
		return result > 0 ? true : false;
	}

	public int insertNewBook(BookDto bookDto) {
		System.out.println(CLASS_NAME.concat("insertNewBook()"));
		
		List<String> args = new ArrayList<String>();
		
		String sql = "insert into tbl_book(";
		if (bookDto.getB_thumbnail() != null) {
			sql += "b_thumbnail, ";
			args.add(bookDto.getB_thumbnail());
		}
		
		sql += "b_name, ";
		args.add(bookDto.getB_name());
		
		sql += "b_author, ";
		args.add(bookDto.getB_author());
		
		sql += "b_publisher, ";
		args.add(bookDto.getB_publisher());
		
		sql += "b_publish_year, ";
		args.add(bookDto.getB_publish_year());
		
		sql += "b_isbn, ";
		args.add(bookDto.getB_isbn());
		
		sql += "b_call_number, ";
		args.add(bookDto.getB_call_number());
		
		sql += "b_rental_able) ";
		// args.add(bookDto.getB_rental_able() + "");
		// args.add(String.valueOf(bookDto.getB_rental_able()));
		args.add(Integer.toString(bookDto.getB_rental_able()));
		
		if (bookDto.getB_thumbnail() != null) {		
		sql += "values(?, ?, ?, ?, ?, ?, ?, ?)";
		
		} else {
			sql += "values(?, ?, ?, ?, ?, ?, ?)";
			
		}
		
		int result = -1;
		try {
			result = jdbcTemplate.update(sql, args.toArray());
			
		} catch (Exception e) {
			e.printStackTrace();
			
		}
				
		return result;
	}
	/*
	public List<BookDto> selectBooksByBName(String b_name) {
		System.out.println(CLASS_NAME.concat("selectBooksByBName()"));
		
		String sql = "select * from tbl_book "
					+ "where b_name like = ?"
					+ "order by b_no DESC";
		
		List<BookDto> bookDtos = null;
		try {
			bookDtos = jdbcTemplate.query(sql, new RowMapper<BookDto>() {

				@Override
				public BookDto mapRow(ResultSet rs, int rowNum) throws SQLException {
					
					BookDto bookDto = new BookDto();
					
					bookDto.setB_no(rs.getInt("b_no"));
		            bookDto.setB_thumbnail(rs.getString("b_thumbnail"));
		            bookDto.setB_name(rs.getString("b_name"));
		            bookDto.setB_author(rs.getString("b_author"));
		            bookDto.setB_publisher(rs.getString("b_publisher"));
		            bookDto.setB_publish_year(rs.getString("b_publish_year"));
		            bookDto.setB_isbn(rs.getString("b_isbn"));
		            bookDto.setB_call_number(rs.getString("b_call_number"));
		            bookDto.setB_rental_able(rs.getInt("b_rental_able"));
		            bookDto.setB_reg_date(rs.getString("b_reg_date"));
		            bookDto.setB_mod_date(rs.getString("b_mod_date"));
					
					return bookDto;
				}
			}, "%" + b_name + "%");
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		return bookDtos.size() > 0 ? bookDtos : null;
	}
	*/
	
	public List<BookDto> selectBooksByBName(String b_name) {
		System.out.println(CLASS_NAME.concat("selectBooksByBName()"));
		
		String sql = "select * from tbl_book "
					+ "where b_name like ? "
					+ "order by b_no DESC";
		
		List<BookDto> bookDtos = new ArrayList<BookDto>();
		try {
			
			RowMapper<BookDto> rowMapper = BeanPropertyRowMapper.newInstance(BookDto.class);
			bookDtos = jdbcTemplate.query(sql, rowMapper, "%" + b_name + "%");
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		return bookDtos.size() > 0 ? bookDtos : null;
	}

	public BookDto selectBookByBNo(int b_no) {
		System.out.println(CLASS_NAME.concat("selectBookByBNo()"));
		
		String sql = "select * from tbl_book where b_no =  ?";
		
		List<BookDto> bookDtos = new ArrayList<BookDto>();
		
		try {
			
			RowMapper<BookDto> rowMapper = BeanPropertyRowMapper.newInstance(BookDto.class);
			bookDtos = jdbcTemplate.query(sql, rowMapper, b_no);
			
		} catch (Exception e) {
			e.printStackTrace();
			
		}
		
		return bookDtos.size() > 0 ? bookDtos.get(0) : null;
	}

	public int updateBook(BookDto bookDto) {
		System.out.println(CLASS_NAME.concat("updateBook()"));
		
		List<String> args = new ArrayList<String>();
		
		String sql = "update tbl_book set ";
		if (bookDto.getB_thumbnail() != null) {
			sql += "b_thumbnail =?, ";
			args.add(bookDto.getB_thumbnail());
		}
		
		sql += "b_name = ?, ";
		args.add(bookDto.getB_name());
		
		sql += "b_author = ?, ";
		args.add(bookDto.getB_author());
		
		sql += "b_publisher = ?, ";
		args.add(bookDto.getB_publisher());
		
		sql += "b_publish_year = ?, ";
		args.add(bookDto.getB_publish_year());
		
		sql += "b_isbn = ?, ";
		args.add(bookDto.getB_isbn());
		
		sql += "b_call_number = ?, ";
		args.add(bookDto.getB_call_number());
		
		sql += "b_rental_able = ? ";
		// args.add(bookDto.getB_rental_able() + "");
		// args.add(String.valueOf(bookDto.getB_rental_able()));
		args.add(Integer.toString(bookDto.getB_rental_able()));
		
		sql += "where b_no = ?";
		args.add(Integer.toString(bookDto.getB_no()));
				
		int result = -1;
		try {
			result = jdbcTemplate.update(sql, args.toArray());
			
		} catch (Exception e) {
			e.printStackTrace();
			
		}
				
		return result;
	}

	public int deleteBookByBNo(int b_no) {
		System.out.println(CLASS_NAME.concat("deleteBookByBNo()"));
		
		String sql = "delete from tbl_book "
					+ "where b_no = ?";
		
		int result = -1;
		
		try {
			result = jdbcTemplate.update(sql, b_no);
						
		} catch (Exception e) {
			e.printStackTrace();
			
		}
		
		return result;
		
	}
	
	

	public List<BookDto> selectAllBooks() {
		System.out.println(CLASS_NAME.concat("selectAllBooks()"));
		
		String sql = "select * from tbl_book "
					 + "order by b_reg_date desc";
		
		List<BookDto> bookDtos = new ArrayList<BookDto>();
		
		try {
			RowMapper<BookDto> rowMapper = BeanPropertyRowMapper.newInstance(BookDto.class);			
			bookDtos = jdbcTemplate.query(sql, rowMapper);
			
		} catch (Exception e) {
			e.printStackTrace();
			
		}
		
		return bookDtos;
	}
	
}
