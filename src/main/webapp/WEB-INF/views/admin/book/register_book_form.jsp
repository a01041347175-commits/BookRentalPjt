<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">

<jsp:include page="../../include/title.jsp" />

<link href="<c:url value='/resources/css/admin/register_book_form.css' />" rel="stylesheet" type="text/css">

<jsp:include page="../include/register_book_form_js.jsp" />

</head>
<body>

	<jsp:include page="../../include/header.jsp" />
	
	<jsp:include page="../include/nav.jsp" />
	
	<section>
		<div id="section_wrap">
			<div class="word">
				<h3>REGISTER BOOK FORM</h3>
			</div>
			
			<div class="register_book_form">
				<form 
					action="<c:url value='/book/admin/registerBookConfirm'/>" 
					name="register_book_form" 
					method="POST" 
					enctype="multipart/form-data">
					
					<input type="text" name="b_name" placeholder="Input book name"><br>
					<input type="text" name="b_author" placeholder="Input book author"><br>
					<input type="text" name="b_publisher" placeholder="Input book publisher"><br>
					<input type="text" name="b_publish_year" placeholder="Input book publish year"><br>
					<input type="text" name="b_isbn" placeholder="Input book ISBN"><br>
					<input type="text" name="b_call_number" placeholder="Input book call number"><br>
					<select name="b_rental_able">
						<option value="">SELECT BOOK RENTAL ABLE</option>
						<option value="0">UNABLE</option>
						<option value="1">ABLE</option>
					</select><br>
					<input type="file" name="file"><br>
					<input type="button" value="register book" onclick="registerBookForm();">
					<input type="reset" value="reset">
					
				</form>
			</div>
			
		</div>
	</section>
	
	<jsp:include page="../../include/footer.jsp" />

</body>
</html>