package com.office.library.user.member;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserMemberServiceImpl implements UserMemberService {

	final private String CLASS_NAME = "[UserMemberService] ";
	
	final private UserMemberDao userMemberDao;
	final private PasswordEncoder passwordEncoder;
	
	// 생성자 주입 방식
	// @Autowired
	public UserMemberServiceImpl(UserMemberDao userMemberDao, PasswordEncoder passwordEncoder) {
		this.userMemberDao = userMemberDao;
		this.passwordEncoder = passwordEncoder;
		
	}
	
	
}
