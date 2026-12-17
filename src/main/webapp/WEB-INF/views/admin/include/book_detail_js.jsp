<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<script>

	function deleteBook(b_no) {
		console.log('deleteBook()');
		
		let result = confirm('도서를 정말 삭제 하시겠습니까?');
		if (result) {
			location.href = '<c:url value="/book/admin/deleteBookConfirm?b_no="/>' + b_no;
		}
		
	}

</script>