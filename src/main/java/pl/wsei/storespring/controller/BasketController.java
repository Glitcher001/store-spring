package pl.wsei.storespring.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import pl.wsei.storespring.dto.BasketDTO;
import pl.wsei.storespring.dto.BasketValueDTO;
import pl.wsei.storespring.dto.ItemDTO;
import pl.wsei.storespring.dto.PromotionDTO;
import pl.wsei.storespring.dto.UserDTO;
import pl.wsei.storespring.service.BasketService;

import java.util.List;

@Tag(name = "Basket", description = "Basket management APIs")
@RestController
@RequestMapping("/api")
public class BasketController {

	private final BasketService basketService;

	@Autowired
	public BasketController(BasketService basketService) {
		this.basketService = basketService;
	}

	@Operation(summary = "Get all baskets")
	@GetMapping("/baskets")
	public ResponseEntity<List<BasketDTO>> getAllBaskets() {
		List<BasketDTO> baskets = basketService.getAllBaskets();
		return ResponseEntity.ok(baskets);
	}

	@Operation(summary = "Get basket by ID")
	@GetMapping("/basket/{id}")
	public ResponseEntity<BasketDTO> getBasketById(@PathVariable Long id) {
		BasketDTO basket = basketService.getBasketById(id);
		return ResponseEntity.ok(basket);
	}

	@Operation(summary = "Get basket value")
	@GetMapping("/basket/{id}/value")
	public ResponseEntity<BasketValueDTO> getBasketValue(@PathVariable Long id) {
		return ResponseEntity.ok(basketService.getBasketValue(id));
	}

	@Operation(summary = "Set basket owner")
	@PutMapping("/basket/{id}/user")
	public ResponseEntity<BasketDTO> setUser(@PathVariable Long id, @RequestBody UserDTO user) {
		return ResponseEntity.ok(basketService.setUser(id, user.getId()));
	}

	@Operation(summary = "Set basket promotion")
	@PutMapping("/basket/{id}/promotion")
	public ResponseEntity<PromotionDTO> setPromotion(@PathVariable Long id, @RequestBody PromotionDTO promotion) {
		return ResponseEntity.ok(basketService.setPromotion(id, promotion));
	}

	@Operation(summary = "Create a new basket")
	@PostMapping("/basket")
	public ResponseEntity<BasketDTO> createBasket(@RequestBody BasketDTO basket) {
		BasketDTO createdBasket = basketService.createBasket(basket);
		return ResponseEntity.status(201).body(createdBasket);
	}

	@Operation(summary = "Add an item to a basket")
	@PostMapping("/basket/{id}/items")
	public ResponseEntity<BasketDTO> addItem(@PathVariable Long id, @RequestBody ItemDTO item) {
		return ResponseEntity.status(201).body(basketService.addItem(id, item));
	}

	@Operation(summary = "Update an existing basket")
	@PutMapping("/basket/{id}")
	public ResponseEntity<BasketDTO> updateBasket(@PathVariable Long id, @RequestBody BasketDTO basket) {
		BasketDTO updatedBasket = basketService.updateBasket(id, basket);
		return ResponseEntity.ok(updatedBasket);
	}

	@Operation(summary = "Delete a basket")
	@DeleteMapping("/basket/{id}")
	public ResponseEntity<Void> deleteBasket(@PathVariable Long id) {
		basketService.deleteBasket(id);
		return ResponseEntity.noContent().build();
	}
}