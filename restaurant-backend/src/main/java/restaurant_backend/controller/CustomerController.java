
package restaurant_backend.controller;

import restaurant_backend.entity.Customer;
import restaurant_backend.repository.CustomerRepository;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@RestController
@RequestMapping("/api/customers")
@CrossOrigin(origins = "*")
public class CustomerController {

    private final CustomerRepository customerRepository;
    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public CustomerController(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody Customer customer) {

        if (customerRepository.existsByEmail(customer.getEmail())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Email already registered!");
        }

        customer.setPassword(
                passwordEncoder.encode(customer.getPassword())
        );

        customerRepository.save(customer);

        return ResponseEntity.ok("Registration Successful!");
    }
}
