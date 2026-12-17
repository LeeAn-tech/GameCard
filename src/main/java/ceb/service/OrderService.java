package ceb.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ceb.model.Order;
import ceb.repository.OrderRepository;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepo;

    public void save(Order order) {
        orderRepo.save(order);
    }

    public Order findById(Integer id) {
        return orderRepo.findById(id);
    }

    public List<Order> findByUserId(Integer userId) {
        return orderRepo.findByUserId(userId);
    }

    public List<Order> findAll() {
        return orderRepo.findAll();
    }

    public void updateStatus(Integer id, String newStatus) {
        orderRepo.updateStatus(id, newStatus);
    }
}
