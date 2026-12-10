package com.office.library.admin.member;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AdminMemberService {

	final private String CLASS_NAME = "[AdminMemberService] ";
	
	// @Autowired
	final private AdminMemberDao adminMemberDao;
	final private PasswordEncoder passwordEncoder;
	
	final static public int ADMIN_ACCOUNT_ALREADY_EXIST = 0;
	final static public int ADMIN_ACCOUNT_ALREADY_SUCCESS = 1;
	final static public int ADMIN_ACCOUNT_ALREADY_FAIL = -1;
	
	@Autowired
	public AdminMemberService(AdminMemberDao adminMemberDao, PasswordEncoder passwordEncoder) {
		this.adminMemberDao = adminMemberDao;
		this.passwordEncoder = passwordEncoder;
	}
	
	public int createAccountConfirm(AdminMemberDto adminMemberDto) {
		System.out.println(CLASS_NAME.concat("createAccountConfirm()"));
		
		// 아이디 중복 체크
		boolean isMember = adminMemberDao.isAdminMember(adminMemberDto.getA_m_id());
		
		int result = 0;
		
		// 회원 가입
		if (!isMember) {
			
			String encodedPassword = passwordEncoder.encode(adminMemberDto.getA_m_pw());
			
			adminMemberDto.setA_m_pw(encodedPassword);
			
			result = adminMemberDao.insertAdminAccount(adminMemberDto);
			
			if (result > 0) {
				System.out.println("CREATE ADMIN ACCOUNT SUCCESS!!");
				return ADMIN_ACCOUNT_ALREADY_SUCCESS;
				
			} else {
				System.out.println("CREATE ADMIN ACCOUNT FAIL!!");
				return ADMIN_ACCOUNT_ALREADY_FAIL;
				
			}
			
		} else {
			System.out.println("ADMIN ACCOUNT ALREADY EXIST!!");
			return ADMIN_ACCOUNT_ALREADY_EXIST;
		}
		
	}

}
