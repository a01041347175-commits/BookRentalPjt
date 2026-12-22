package com.office.library.user.member;

public interface UserMemberService {

	final static public int USER_ACCOUNT_ALREADY_EXIST 	= 0;
	final static public int USER_ACCOUNT_CREATE_SUCCESS = 1;
	final static public int USER_ACCOUNT_CREATE_FAIL 	= -1;
	
	int createAccountConfirm(UserMemberDto userMemberDto);

}
