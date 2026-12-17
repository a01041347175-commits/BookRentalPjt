<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<script>

	function modifyBookForm() {
		console.log('modifyBookForm()');
		
		let form = document.modify_book_form;
		if (form.b_name.value === '') {
			alert('Input book name!!');
			form.b_name.focus();
			
		} else if (form.b_author.value === '') {
			alert('Input book author!!');
			form.b_author.focus();
			
		} else if (form.b_publisher.value === '') {
			alert('Input book publisher!!');
			form.b_publisher.focus();
			
		} else if (form.b_publish_year.value === '') {
			alert('Input book publish year!!');
			form.b_publish_year.focus();
			
		} else if (form.b_isbn.value === '') {
			alert('Input book isbn!!');
			form.b_isbn.focus();
			
		} else if (form.b_call_number.value === '') {
			alert('Input book call number!!');
			form.b_call_number.focus();
			
		} else if (form.b_rental_able.value === '') {
			alert('Select rental able!!');
			form.b_rental_able.focus();
			
		} else {
			form.submit();
			
		}
		
	}

</script>