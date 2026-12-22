package com.office.library.user.member;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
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
	@GetMapping("/createAccountForm")
	public String createAccountForm() {
		System.out.println(CLASS_NAME.concat("createAccountForm()"));
		
		String nextPage = "user/member/create_account_form";
		
		return nextPage;
		
	}
	
	/*
	 * 회원 가입 확인
	 */
	@PostMapping("/createAccountConfirm")
	public String createAccountConfirm(UserMemberDto userMemberDto) {
		System.out.println(CLASS_NAME.concat("createAccountConfirm()"));
		
		String nextPage = "user/member/create_account_ok";
		
		int result = userMemberService.createAccountConfirm(userMemberDto);
		if (result <= UserMemberServiceImpl.USER_ACCOUNT_ALREADY_EXIST)
			nextPage = "user/member/create_account_ng";
		
		return nextPage;
		
	}
	
	/*
	 * 로그인 양식
	 */
	@GetMapping("/loginForm")
	public String loginForm() {
		System.out.println(CLASS_NAME.concat("loginForm()"));
		
		String nextPage = "user/member/login_form";
		
		return nextPage;
	}
	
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
