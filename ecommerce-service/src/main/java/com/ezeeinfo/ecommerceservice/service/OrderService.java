package com.ezeeinfo.ecommerceservice.service;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ezeeinfo.ecommerceservice.dto.OrderDto;
import com.ezeeinfo.ecommerceservice.exception.InsufficientAmountException;
import com.ezeeinfo.ecommerceservice.exception.OrderNotFoundException;
import com.ezeeinfo.ecommerceservice.exception.ProductNotFoundException;
import com.ezeeinfo.ecommerceservice.model.Order;
import com.ezeeinfo.ecommerceservice.model.Product;
import com.ezeeinfo.ecommerceservice.repository.OrderRepository;
import com.ezeeinfo.ecommerceservice.repository.ProductRepository;

@Service
public class OrderService {
	@Autowired
	OrderRepository orderRepository;
	@Autowired
	ProductRepository productRepository;

	// ========================================================
	// CONVERT ORDER TO ORDER DTO
	// ========================================================
	public OrderDto orderToDto(Order order) {
		return OrderDto.builder().id(order.getId()).status(order.getStatus())
				.orderItemNames(order.getItems() == null
	                    ? List.of()
	                            : order.getItems().stream().map(item -> item.getProduct().getName()).toList()).build();
	}

	// ========================================================
	// CONVERT ORDER TO ORDER DTO
	// ========================================================

	// ========================================================
	// GET ALL ORDER
	// ========================================================
	public List<OrderDto> getAllOrders() {
		return orderRepository.findAll().stream().map(order -> orderToDto(order)).collect(Collectors.toList());
	}
	// ========================================================
	// GET ALL ORDER
	// ========================================================

	// ========================================================
	// GET ORDER BY ID
	// ========================================================
	public OrderDto getOrderById(Long id) {
		if (!orderRepository.findById(id).isPresent()) {
			throw new OrderNotFoundException("Order id " + id + " is not found");
		}

		Order order = orderRepository.findById(id).get();
		return orderToDto(order);
	}
	// ========================================================
	// GET ORDER BY ID
	// ========================================================

	// ========================================================
	// ADD ORDER
	// ========================================================
	
	public OrderDto addOrder(Order order) {
		AtomicReference<Double> amount = new AtomicReference<>(0.0);
		 //if order has id, and that id already present in db, that is duplicate order.
		if (order.getId() != null && orderRepository.findById(order.getId()).isPresent()) {
			throw new IllegalArgumentException("Order Already Exists");
		}
		if (order.getPayment() != null) { // if payment is available for input order,
			order.getPayment().setOrder(order);   //at that time only we copy order id
		}									// for that particular payment (in payment table)
			
		
		if (order.getItems() != null) { // if OrderItems are available for input order,
			                            //at that time only we copy order
										// id for each order item ( in order item table)
			
			order.getItems().forEach(item -> {
				item.setOrder(order);
				Long productId = item.getProduct().getId();
				Product product = productRepository.findById(productId) 
						.orElseThrow(() -> new ProductNotFoundException("Product id " + productId + " not found"));
				amount.set(amount.get()+product.getPrice());
				
				item.setProduct(product);  //if such product is present in db, we set product for that Order item
			});
			
			if(order.getPayment() == null) {
			    throw new IllegalArgumentException("Payment details required");
			}
			
			if(amount.get()>order.getPayment().getAmount()) {
				throw new InsufficientAmountException("Your payment amount is "+order.getPayment().getAmount()+". But this order worth "+amount);
			}
			
		}
		return orderToDto(orderRepository.save(order));
	}
	// ========================================================
	// ADD ORDER
	// ========================================================

	// ========================================================
	// UPDATE ORDER
	// ========================================================
	public OrderDto updateOrder(Order order) {
		orderRepository.findById(order.getId()).orElseThrow(()->new OrderNotFoundException("Order "+order+" not found"));
		return orderToDto(orderRepository.save(order));
	}
	// ========================================================
	// UPDATE ORDER
	// ========================================================

	// ========================================================
	// DELETE ORDER
	// ========================================================
	public OrderDto deleteOrderById(Long id) {
		 Order order = orderRepository.findById(id).orElseThrow(()->new OrderNotFoundException("Order id "+id+" not found"));
		orderRepository.deleteById(id);
		return orderToDto(order);
	}
	// ========================================================
	// DELETE ORDER
	// ========================================================
}
