package com.office.library.admin.member;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AdminMemberService {

	final private String CLASS_NAME = "[AdminMemberService] ";
	
	final private AdminMemberDao adminMemberDao;
	final private PasswordEncoder passwordEncoder;
	
	final static public int ADMIN_ACCOUNT_ALREADY_EXIST = 0;
	final static public int ADMIN_ACCOUNT_CREATE_SUCCESS = 1;
	final static public int ADMIN_ACCOUNT_CREATE_FAIL = -1;
	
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
				return ADMIN_ACCOUNT_CREATE_SUCCESS;
				
			} else {
				System.out.println("CREATE ADMIN ACCOUNT FAIL!!");
				return ADMIN_ACCOUNT_CREATE_FAIL;
			}
			
		} else {
			System.out.println("ADMIN ACCOUNT ALREADY EXIST!!");
			return ADMIN_ACCOUNT_ALREADY_EXIST;
			
		}
		
	}

	public String loginConfirm(AdminMemberDto adminMemberDto) {
		System.out.println(CLASS_NAME.concat("loginConfirm()"));
		
		AdminMemberDto selectedAdminMemberDto = 
				adminMemberDao.selectAdminByAMId(adminMemberDto.getA_m_id());
		
		if (selectedAdminMemberDto != null 
				&&
			passwordEncoder.matches(adminMemberDto.getA_m_pw(), selectedAdminMemberDto.getA_m_pw())) {
			
			System.out.println(CLASS_NAME.concat("LOGIN SUCCESS!!"));
			
			return selectedAdminMemberDto.getA_m_id();
			
		} else {
			System.out.println(CLASS_NAME.concat("LOGIN FAIL!!"));
			
			return null;
			
		}
			
	}

	public List<AdminMemberDto> listupAdmin() {
		System.out.println(CLASS_NAME.concat("listupAdmin()"));
		
		return adminMemberDao.selectAdmins();
		
	}

	public void setAdminApproval(int a_m_no) {
		System.out.println(CLASS_NAME.concat("setAdminApproval()"));
		
		int result = adminMemberDao.updateAdminApproval(a_m_no);
		
		if (result > 0) {
			System.out.println(CLASS_NAME.concat("ADMIN APPROVAL UPDATE SUCCESS!!"));
			
		} else {
			System.out.println(CLASS_NAME.concat("ADMIN APPROVAL UPDATE FAIL!!"));
			
		}
		
	}

}
