package com.office.library.user.member;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/user/member")
public class UserMemberController {

	final private String CLASS_NAME = "[UserMemberController] ";
	
	final private UserMemberService userMemberService;
	
	// 생성자 주입
	public UserMemberController(UserMemberService userMemberService) {
		this.userMemberService = userMemberService;
		
	}
	
	/*
	 * 회원 가입 양식
	 */
	
	/*
	 * 회원 가입 확인
	 */
	
	/*
	 * 로그인 양식
	 */
	
	/*
	 * 로그인 확인
	 */
	
	/*
	 * 계정 수정 양식
	 */
	
	/*
	 * 계정 수정 확인
	 */
	
	/*
	 * 회원 로그 아웃 확인
	 */
	
	/*
	 * 비밀번호 찾기 양식
	 */
	
	/*
	 * 비밀번호 찾기 확인
	 */
	
}
