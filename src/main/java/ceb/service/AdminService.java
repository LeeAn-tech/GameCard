package ceb.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ceb.repository.CardVaultRepository;
import ceb.repository.OrderRepository;
import ceb.repository.ProductRepository;
import ceb.repository.SupportTicketRepository;
import ceb.repository.UserRepository;

@Service
public class AdminService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private CardVaultRepository cardVaultRepository;

    @Autowired
    private SupportTicketRepository ticketRepository;

    public int getTotalUsers() {
        return userRepository.countUsers();
    }

    public int getTotalProducts() {
        return productRepository.countProducts();
    }

    public int getTotalOrders() {
        return orderRepository.countOrders();
    }

    public double getTotalRevenue() {
        return orderRepository.totalRevenue();
    }

    public int getTotalAvailableCards() {
        return cardVaultRepository.countTotalAvailable();
    }

    public int getTotalSoldCards() {
        return cardVaultRepository.countTotalSold();
    }

    public int getOpenTicketsCount() {
        return ticketRepository.countOpenTickets();
    }
}
