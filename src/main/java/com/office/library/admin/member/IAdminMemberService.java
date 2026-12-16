package com.office.library.admin.member;

import java.util.List;

public interface IAdminMemberService {

	public int createAccountConfirm(AdminMemberDto adminMemberDto);

	public String loginConfirm(AdminMemberDto adminMemberDto);

	public List<AdminMemberDto> listupAdmin();

	public void setAdminApproval(int a_m_no);

	public AdminMemberDto modifyAccountForm(String a_m_id);

	public int modifyAccountConfirm(AdminMemberDto adminMemberDto);

	public int findPasswordConfirm(AdminMemberDto adminMemberDto);

	
}
