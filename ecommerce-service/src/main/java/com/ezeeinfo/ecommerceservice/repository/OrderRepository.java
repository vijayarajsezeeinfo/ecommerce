package com.ezeeinfo.ecommerceservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ezeeinfo.ecommerceservice.model.Order;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

}
