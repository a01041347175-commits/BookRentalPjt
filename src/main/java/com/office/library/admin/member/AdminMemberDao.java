package com.office.library.admin.member;

import org.springframework.stereotype.Repository;

@Repository
public class AdminMemberDao {

	final private String CLASS_NAME = "[AdminMemberDao] ";
	
	public boolean isAdminMember(String a_m_id) {
		System.out.println(CLASS_NAME.concat("isAdminMember()"));
		
		return false;
	}

	public int insertAdminAccount(AdminMemberDto adminMemberDto) {
		System.out.println(CLASS_NAME.concat("insertAdminAccount()"));
		
		return 0;
	}

}
