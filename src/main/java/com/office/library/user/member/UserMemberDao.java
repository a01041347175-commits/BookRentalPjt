package com.office.library.user.member;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class UserMemberDao {

	final private String CLASS_NAME = "[UserMemberDao] ";
	
	final private JdbcTemplate jdbcTemplate;
	
	public UserMemberDao(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
		
	}

	public boolean isUserMember(String u_m_id) {
		System.out.println(CLASS_NAME.concat("isUserMember()"));
		
		String sql =  "select count(*) from tbl_user_member "
					+ "where u_m_id = ?";
		
		int result = -1;
		try {
			result = jdbcTemplate.queryForObject(sql, Integer.class, u_m_id);
			
		} catch (Exception e) {
			e.printStackTrace();
			
		}
		
		return result > 0 ? true : false;
		
	}

	public int insertNewMember(UserMemberDto userMemberDto) {
		System.out.println(CLASS_NAME.concat("insertNewMember()"));
		
		String sql =  "insert into tbl_user_member("
					+ "u_m_id, "
					+ "u_m_pw, "
					+ "u_m_name, "
					+ "u_m_gender, "
					+ "u_m_mail, "
					+ "u_m_phone) values(?, ?, ?, ?, ?, ?)";
		
		int result = -1;
		try {
			result = jdbcTemplate.update(sql, 
											userMemberDto.getU_m_id(),
											userMemberDto.getU_m_pw(),
											userMemberDto.getU_m_name(), 
											userMemberDto.getU_m_gender(),
											userMemberDto.getU_m_mail(),
											userMemberDto.getU_m_phone());
			
		} catch (Exception e) {
			e.printStackTrace();
			
		}
		
		return result;
		
	}
	
}





