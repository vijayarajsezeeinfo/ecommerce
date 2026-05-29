package com.ezeeinfo.ecommerceservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

//	@ExceptionHandler(Exception.class)
//	public ResponseEntity<String> handleException(Exception e){
//		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//				.body("Something went wrong "+e.getMessage());
//	}
	
	@ExceptionHandler(ProductNotFoundException.class)
	public ResponseEntity<String> handleProductNotFound(ProductNotFoundException e){
		return ResponseEntity.status(HttpStatus.NOT_FOUND)
				.body("Exception: "+e.getMessage());
	}
	
	@ExceptionHandler(OrderNotFoundException.class)
	public ResponseEntity<String> handleOrderNotFound(OrderNotFoundException e){
		return ResponseEntity.status(HttpStatus.NOT_FOUND)
				.body("Exception: "+e.getMessage());
	}
	
	@ExceptionHandler(InsufficientAmountException.class)
	public ResponseEntity<String> handleInsufficientAmount(InsufficientAmountException e){
		return ResponseEntity.status(HttpStatus.NOT_FOUND)
				.body("Exception: "+e.getMessage());
	}
}
