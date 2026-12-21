package com.office.library.book.admin;

import java.util.List;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

import com.office.library.book.BookDto;
import com.office.library.book.admin.util.UploadFileService;

@Controller
@RequestMapping("/book/admin")
public class BookController {
	
	final private String CLASS_NAME = "[BookController] ";
	
	final private BookService bookService;
	final private UploadFileService uploadFileService;
	
	@Autowired
	public BookController(BookService bookService, UploadFileService uploadFileService) {
		this.bookService = bookService;
		this.uploadFileService = uploadFileService;
		
	}
	
	/*
	 * 도서 등록 양식
	 */
	@GetMapping("/registerBookForm")
	public String registerBookForm() {
		System.out.println(CLASS_NAME.concat("registerBookForm()"));
		
		String nextPage = "admin/book/register_book_form";
		
		return nextPage;
		
	}
	
	/*
	 * 도서 등록 확인
	 */
	@PostMapping("/registerBookConfirm")
	public String registerBookConfirm(
			BookDto bookDto, 
			@RequestParam("file") MultipartFile file) {
		System.out.println(CLASS_NAME.concat("registerBookForm()"));
		
		String nextPage = "admin/book/register_book_ok";
		
		// save file
		if (!file.getOriginalFilename().equals("")) {
			String savedFileName = uploadFileService.upload(file);
			if (savedFileName != null) {
				bookDto.setB_thumbnail(savedFileName);
			}
			
		}
		
		// to Service
		int result = bookService.registerBookConfirm(bookDto);
		
		if (result == BookService.BOOK_ISBN_ALREADY_EXIT
				|| 
				result == BookService.BOOK_REGISTER_FAIL) {
			nextPage = "admin/book/register_book_ng";
		}
		
		return nextPage;
		
	}
	
	@GetMapping("/searchBookConfrim")
	public String searchBookConfrim(BookDto bookDto, Model model) {
		System.out.println(CLASS_NAME.concat("searchBookConfrim()"));
		
		String nextPage = "admin/book/search_book";
		
		List<BookDto> bookDtos = 
				bookService.searchBookConfrim(bookDto.getB_name());
		
		model.addAttribute("bookDtos", bookDtos);
		
		return nextPage;
		
	}
	
	/*
	 * 도서 상세 확인
	 */
	@GetMapping("/bookDetail")
	public ModelAndView bookDetail(@RequestParam/*("b_no")*/int b_no, Model model) {
		System.out.println(CLASS_NAME.concat("bookDetail()"));
		
		String nextPage = "admin/book/book_detail";
		
		BookDto bookDto = bookService.bookDetail(b_no);
		
		ModelAndView modelAndView = new ModelAndView();
		modelAndView.setViewName(nextPage);
		modelAndView.addObject("bookDto", bookDto);
		
		return modelAndView;
	}
	
	// 도서 수정 양식
	@GetMapping("/modifyBookForm")
	public String modifyBookForm(
			@RequestParam/*("b_no")*/ int b_no, 
			Model model, 
			HttpSession session) {
		System.out.println(CLASS_NAME.concat("modifyBookForm()"));
		
		String nextPage = "admin/book/modify_book_form";
		
		Object obj = session.getAttribute("signInedAdminMemberID");
		if (obj == null) {
			return "redirect:/admin/member/loginForm";
		}
				
		BookDto bookDto = bookService.modifyBookForm(b_no);
		
		model.addAttribute("bookDto", bookDto);
		
		return nextPage;
	}
	
	// 도서 수정 확인
	@PostMapping("/modifyrBookConfirm")
	public String modifyrBookConfirm(
				BookDto bookDto, 
				@RequestParam("file") MultipartFile file) {
		System.out.println(CLASS_NAME.concat("modifyrBookConfirm()"));
		
		String nextPage = "admin/book/modify_book_ok";
		
		// save file
		if (!file.getOriginalFilename().equals("")) {
			String savedFileName = uploadFileService.upload(file);
			if (savedFileName != null) {
				bookDto.setB_thumbnail(savedFileName);
			}
					
		}
				
		// to Service
		int result = bookService.modifyBookConfirm(bookDto);
				
		if (result <= BookService.BOOK_MODIFY_FAIL) {
			nextPage = "admin/book/modify_book_ng";
		}
		
		return nextPage;
	}
	
	// 도서 삭제 확인
	@GetMapping("/deleteBookConfirm")
	public String deleteBookConfirm(HttpSession session, @RequestParam/*("b_no")*/int b_no) {
		System.out.println(CLASS_NAME.concat("deleteBookConfirm()"));
		
		String nextPage = "admin/book/delete_book_ok";
		
		Object obj = session.getAttribute("signInedAdminMemberID");
		if (obj == null) {
			return "redirect:/admin/member/loginForm";
		}
		
		int result = bookService.deleteBookConfirm(b_no);
		if (result <= 0) {
			nextPage = "admin/book/delete_book_ng";
		}
		
		return nextPage;
	}
	
	@GetMapping("/getAllBooks")
	public String getAllBooks(Model model) {
		System.out.println(CLASS_NAME.concat("getAllBooks()"));
		
		String nextPage = "admin/book/full_list_of_books";
		
		List<BookDto> bookDtos = bookService.getAllBooks();
		
		model.addAttribute("bookDtos", bookDtos);
		
		return nextPage;
		
	}
	
}
