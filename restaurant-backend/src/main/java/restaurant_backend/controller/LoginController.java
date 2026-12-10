
package restaurant_backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;
import restaurant_backend.entity.Customer;
import restaurant_backend.repository.CustomerRepository;

@RestController
@RequestMapping("/api")
@CrossOrigin(
    origins = "http://127.0.0.1:5500",
    allowCredentials = "true"
)
public class LoginController {

    private final CustomerRepository customerRepository;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public LoginController(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @PostMapping("/login")
    public String login(
            @RequestBody LoginRequest request,
            HttpSession session) {

        if ("admin@royalrestaurant.com".equals(request.getEmail())
                && "admin123".equals(request.getPassword())) {

            session.setAttribute("role", "ADMIN");
            return "Admin Login Successful!";
        }

        Customer customer = customerRepository
                .findByEmail(request.getEmail())
                .orElse(null);

        if (customer != null &&
                passwordEncoder.matches(
                        request.getPassword(),
                        customer.getPassword())) {

            session.setAttribute("role", "CUSTOMER");
            session.setAttribute("customerId", customer.getId());

            return "Customer Login Successful!";
        }

        return "Invalid Email or Password!";
    }

    @GetMapping("/admin/check")
    public ResponseEntity<String> checkAdmin(HttpSession session) {

        if ("ADMIN".equals(session.getAttribute("role"))) {
            return ResponseEntity.ok("Admin verified!");
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body("Unauthorized access!");
    }

    @GetMapping("/customer/check")
    public ResponseEntity<String> checkCustomer(HttpSession session) {

        Object role = session.getAttribute("role");
        Object customerId = session.getAttribute("customerId");

        return ResponseEntity.ok(
            "Role: " + role + " | Customer ID: " + customerId
        );
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "Logout Successful!";
    }

    public static class LoginRequest {

        private String email;
        private String password;

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }
}
