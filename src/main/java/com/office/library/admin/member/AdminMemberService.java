package com.office.library.admin.member;

import java.security.SecureRandom;
import java.util.Date;
import java.util.List;

import javax.mail.internet.MimeMessage;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.mail.javamail.MimeMessagePreparator;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AdminMemberService implements IAdminMemberService {

	final private String CLASS_NAME = "[AdminMemberService] ";
	
	final private AdminMemberDao adminMemberDao;
	final private PasswordEncoder passwordEncoder;
	final private JavaMailSenderImpl javaMailSenderImpl;
	
	final static public int ADMIN_ACCOUNT_ALREADY_EXIST = 0;
	final static public int ADMIN_ACCOUNT_CREATE_SUCCESS = 1;
	final static public int ADMIN_ACCOUNT_CREATE_FAIL = -1;
	
	@Autowired
	public AdminMemberService(
			AdminMemberDao adminMemberDao, 
			PasswordEncoder passwordEncoder, 
			JavaMailSenderImpl javaMailSenderImpl) {
		this.adminMemberDao = adminMemberDao;
		this.passwordEncoder = passwordEncoder;
		this.javaMailSenderImpl = javaMailSenderImpl;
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

	public AdminMemberDto modifyAccountForm(String a_m_id) {
		System.out.println(CLASS_NAME.concat("modifyAccountForm()"));
		
		AdminMemberDto selectedAdminMemberDto =
				adminMemberDao.selectAdminMemberByAMId(a_m_id);
		
		return selectedAdminMemberDto;
		
	}

	public int modifyAccountConfirm(AdminMemberDto adminMemberDto) {
		System.out.println(CLASS_NAME.concat("modifyAccountConfirm()"));
		
		String encodedPassword =  passwordEncoder.encode(adminMemberDto.getA_m_pw());
		adminMemberDto.setA_m_pw(encodedPassword);
		
		return adminMemberDao.updateMemberByAMNo(adminMemberDto);
		
	}

	public int findPasswordConfirm(AdminMemberDto adminMemberDto) {
		System.out.println(CLASS_NAME.concat("findPasswordConfirm()"));
		
		// 1. id, name, mail 을 가지고 인증(authentication)
		AdminMemberDto authenticatedAdminMemberDto = 
				adminMemberDao.selectAdminMIdAndMNameAndMMail(
										adminMemberDto.getA_m_id(),
										adminMemberDto.getA_m_name(),
										adminMemberDto.getA_m_mail());
		
		// 2. 새 비밀번호 생성
		// 3. DB에 새 비밀번호 업데이트
		int result = 0;
		if (authenticatedAdminMemberDto != null) {
			String newPassword = createNewPassword();  // 8자리 새 비밀번호
			result = adminMemberDao.updatePassword(
											authenticatedAdminMemberDto.getA_m_id(), 
											passwordEncoder.encode(newPassword));
			
			if (result > 0) {
				// 4. 사용자한테 새 비밀번호 메일 발송
				sendNewPasswordByMail(authenticatedAdminMemberDto.getA_m_mail(), newPassword);
				return result;
			}
			
			
		}
		
		return result;
		
	}
	
	// 비밀번호 생성기
	private String createNewPassword() {
		System.out.println(CLASS_NAME.concat("createNewPassword()"));
		
		char[] chars = new char[] {
				'0', '1', '2', '3', '4', '5', '6', '7', '8', '9',
				'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j',
				'k', 'l', 'm', 'n', 'o', 'p', 'q', 'r', 's', 't',
				'u', 'v', 'w', 'x', 'y', 'z'
				};
		
		StringBuffer stringBuffer = new StringBuffer();
		SecureRandom secureRandom = new SecureRandom();
		secureRandom.setSeed(new Date().getTime());
		
		int index = 0;				// 0
		int length = chars.length;  // 36
		
		for (int i = 0; i < 8; i++) {
			index = secureRandom.nextInt(length);  // 0 ~ 35
			
			if (index % 2 == 0) {
				stringBuffer.append(String.valueOf(chars[index]).toUpperCase());
			} else {
				stringBuffer.append(String.valueOf(chars[index]).toLowerCase());
			}
		}
		
		System.out.println(CLASS_NAME.concat("New PW: " + stringBuffer.toString()));
		
		return stringBuffer.toString();
		
	}
	
	private void sendNewPasswordByMail(String toMailAddr, String newPassword) {
		System.out.println(CLASS_NAME.concat("sendNewPasswordByMail()"));
		
		final MimeMessagePreparator mimeMessagePreparator = new MimeMessagePreparator() {
			
			@Override
			public void prepare(MimeMessage mimeMessage) throws Exception {
				final MimeMessageHelper mimeMessageHelper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
				mimeMessageHelper.setTo("pyspjh92@hanmail.net");
//				mimeMessageHelper.setTo(toMailAddr);
				mimeMessageHelper.setSubject("[한국 도서관] 새 비밀번호 안내입니다.");
				mimeMessageHelper.setText("새 비밀번호 : " + newPassword, true);
				
			}
			
		};
		
		javaMailSenderImpl.send(mimeMessagePreparator);
		
	}


}







