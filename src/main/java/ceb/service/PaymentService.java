package ceb.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ceb.model.Order;
import ceb.model.User;
import ceb.repository.OrderRepository;

@Service
public class PaymentService {

    @Autowired
    private OrderRepository orderRepository;

    public boolean createOrder(User user, double totalAmount) {
        try {
            Order order = new Order();
            order.setUser(user);
            order.setNgayDat(LocalDateTime.now());
            order.setTongTien(totalAmount);
            order.setTrangThai("PAID");

            orderRepository.save(order);
            return true;

        } catch (Exception e) {
            return false;
        }
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Order getOrderById(Integer id) {
        return orderRepository.findById(id);
    }

    public List<Order> getOrdersByUser(Integer userId) {
        return orderRepository.findByUserId(userId);
    }

    public boolean updateOrderStatus(Integer orderId, String status) {
        return orderRepository.updateStatus(orderId, status) > 0;
    }

    public boolean deleteOrder(Integer id) {
        return orderRepository.delete(id) > 0;
    }

    public int countOrders() {
        return orderRepository.countOrders();
    }

    public double totalRevenue() {
        return orderRepository.totalRevenue();
    }
}
