package com.office.library.user.member;

import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserMemberServiceImpl implements UserMemberService {

	final private String CLASS_NAME = "[UserMemberService] ";
	
	final private UserMemberDao userMemberDao;
	final private PasswordEncoder passwordEncoder;
	final private JavaMailSenderImpl javaMailSenderImpl;
	
	// 생성자 주입 방식
	// @Autowired
	public UserMemberServiceImpl(
			UserMemberDao userMemberDao, 
			PasswordEncoder passwordEncoder, 
			JavaMailSenderImpl javaMailSenderImpl
			) {
		this.userMemberDao = userMemberDao;
		this.passwordEncoder = passwordEncoder;
		this.javaMailSenderImpl = javaMailSenderImpl;
		
	}

	@Override
	public int createAccountConfirm(UserMemberDto userMemberDto) {
		System.out.println(CLASS_NAME.concat("createAccountConfirm()"));
		
		// 1. ID 중복 체크
		boolean isMember = userMemberDao.isUserMember(userMemberDto.getU_m_id());
		
		// 2. 회원 가입
		if (!isMember) {
			String encodedPassword = passwordEncoder.encode(userMemberDto.getU_m_pw());
			userMemberDto.setU_m_pw(encodedPassword);
			int result = userMemberDao.insertNewMember(userMemberDto);
			
			if (result > 0) {
				return USER_ACCOUNT_CREATE_SUCCESS;
				
			} else {
				return USER_ACCOUNT_CREATE_FAIL;
				
			}
			
		} else {
			return USER_ACCOUNT_ALREADY_EXIST;
			
		}
		
	}
	
}







