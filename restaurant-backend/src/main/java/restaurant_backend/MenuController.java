package restaurant_backend;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/menu")

@CrossOrigin(
    origins = {
        "https://royal-restaurant-a5nz.onrender.com",
        "http://127.0.0.1:5500"
    },
    allowCredentials = "true"
)


public class MenuController {

    private final MenuRepository menuRepository;

    public MenuController(MenuRepository menuRepository) {
        this.menuRepository = menuRepository;
    }

    // Get all menu items
    @GetMapping
    public List<Menu> getAllMenu() {
        return menuRepository.findAll();
    }

    // Add new menu item
    @PostMapping
    public Menu addMenu(@RequestBody Menu menu) {
        return menuRepository.save(menu);
    }
    // Update menu item
@PutMapping("/{id}")
public Menu updateMenu(@PathVariable Long id, @RequestBody Menu updatedMenu) {

    Menu menu = menuRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Menu item not found"));

    menu.setName(updatedMenu.getName());
    menu.setDescription(updatedMenu.getDescription());
    menu.setPrice(updatedMenu.getPrice());
    menu.setCategory(updatedMenu.getCategory());

    return menuRepository.save(menu);
}
}

