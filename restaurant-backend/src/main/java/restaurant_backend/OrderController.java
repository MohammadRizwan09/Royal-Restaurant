
package restaurant_backend;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(
    origins = "http://127.0.0.1:5500",
    allowCredentials = "true"
)
public class OrderController {

    private final OrderRepository orderRepository;

    public OrderController(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    // Admin: Get all orders
    @GetMapping
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    // Customer: Place new order
    @PostMapping
    public ResponseEntity<?> addOrder(
            @RequestBody Order order,
            HttpSession session) {

        if (!"CUSTOMER".equals(session.getAttribute("role"))) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Please login as customer!");
        }

        Long customerId =
                (Long) session.getAttribute("customerId");

        if (customerId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Customer session not found!");
        }

        order.setCustomerId(customerId);

        if (order.getStatus() == null || order.getStatus().isBlank()) {
            order.setStatus("Pending");
        }

        return ResponseEntity.ok(orderRepository.save(order));
    }

    // Customer: Get only their own orders
    @GetMapping("/my-orders")
    public ResponseEntity<?> getMyOrders(HttpSession session) {

        if (!"CUSTOMER".equals(session.getAttribute("role"))) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Please login as customer!");
        }

        Long customerId =
                (Long) session.getAttribute("customerId");

        if (customerId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Customer session not found!");
        }

        return ResponseEntity.ok(
                orderRepository.findByCustomerId(customerId)
        );
    }

    // Admin: Update order status
    @PutMapping("/{id}/status")
    public Order updateOrderStatus(
            @PathVariable Long id,
            @RequestBody Order updatedOrder) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found!"));

        String status = updatedOrder.getStatus();

        if (status == null ||
                !List.of("Pending", "Preparing", "Ready", "Delivered")
                        .contains(status)) {
            throw new IllegalArgumentException("Invalid order status!");
        }

        order.setStatus(status);

        return orderRepository.save(order);
    }

    // Admin: Delete order
    @DeleteMapping("/{id}")
    public String deleteOrder(@PathVariable Long id) {

        if (!orderRepository.existsById(id)) {
            return "Order not found!";
        }

        orderRepository.deleteById(id);

        return "Order deleted successfully!";
    }
}
