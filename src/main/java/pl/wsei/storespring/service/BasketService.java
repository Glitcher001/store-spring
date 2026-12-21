package pl.wsei.storespring.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.wsei.storespring.dto.BasketDTO;
import pl.wsei.storespring.dto.BasketValueDTO;
import pl.wsei.storespring.dto.ItemDTO;
import pl.wsei.storespring.dto.PromotionDTO;
import pl.wsei.storespring.dto.UserDTO;
import pl.wsei.storespring.exception.ResourceNotFoundException;
import pl.wsei.storespring.model.Basket;
import pl.wsei.storespring.model.Item;
import pl.wsei.storespring.model.Promotion;
import pl.wsei.storespring.model.User;
import pl.wsei.storespring.repository.BasketRepository;
import pl.wsei.storespring.repository.ItemRepository;
import pl.wsei.storespring.repository.PromotionRepository;
import pl.wsei.storespring.repository.UserRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class BasketService {

	private final BasketRepository basketRepository;
	private final ItemRepository itemRepository;
	private final PromotionRepository promotionRepository;
	private final UserRepository userRepository;

	@Autowired
	public BasketService(BasketRepository basketRepository, ItemRepository itemRepository,
						 PromotionRepository promotionRepository, UserRepository userRepository) {
		this.basketRepository = basketRepository;
		this.itemRepository = itemRepository;
		this.promotionRepository = promotionRepository;
		this.userRepository = userRepository;
	}

	public BasketDTO createBasket(BasketDTO basketDto) {
		Basket basket = BasketDTO.toEntity(basketDto);
		return BasketDTO.fromEntity(basketRepository.saveAndFlush(basket));
	}

	@Transactional(readOnly = true)
	public BasketDTO getBasketById(Long id) {
		return BasketDTO.fromEntity(basketRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Basket not found")));
	}

	@Transactional(readOnly = true)
	public List<BasketDTO> getAllBaskets() {
		return basketRepository.findAllWithItems().stream().map(BasketDTO::fromEntity).toList();
	}

	@Transactional(readOnly = true)
	public BasketValueDTO getBasketValue(Long id) {
		Basket basket = basketRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Basket not found"));
		BigDecimal value = itemRepository.sumValue(id);
		if (value == null) {
			value = BigDecimal.ZERO;
		}
		if (basket.getPromotion() != null) {
			BigDecimal percentage = basket.getPromotion().getPercentage();
			value = value.multiply(BigDecimal.valueOf(100).subtract(percentage)).movePointLeft(2);
		}
		return new BasketValueDTO(id, value.setScale(2, RoundingMode.HALF_UP));
	}

	public BasketDTO setUser(Long basketId, Long userId) {
		Basket basket = basketRepository.findById(basketId)
				.orElseThrow(() -> new ResourceNotFoundException("Basket not found"));
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));
		basketRepository.findByUserId(userId).ifPresent(existing -> {
			if (existing.getId() != basket.getId()) {
				throw new IllegalArgumentException("User already has a basket");
			}
		});
		basket.setUser(user);
		return BasketDTO.fromEntity(basket);
	}

	public PromotionDTO setPromotion(Long id, PromotionDTO dto) {
		Basket basket = basketRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Basket not found"));
		BigDecimal percentage = dto.getPercentage();
		if (percentage == null || percentage.signum() < 0 ||
				percentage.compareTo(BigDecimal.valueOf(100)) > 0) {
			throw new IllegalArgumentException("Promotion percentage must be between 0 and 100");
		}
		try {
			percentage = percentage.setScale(2, RoundingMode.UNNECESSARY);
		} catch (ArithmeticException e) {
			throw new IllegalArgumentException("Promotion percentage must have at most two decimal places");
		}

		Promotion promotion = basket.getPromotion();
		if (promotion == null) {
			promotion = new Promotion();
		}
		promotion.setPercentage(percentage);
		basket.setPromotion(promotionRepository.save(promotion));
		return PromotionDTO.fromEntity(promotion);
	}

	public BasketDTO updateBasket(Long id, BasketDTO basketDetails) {
		Basket basket = basketRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Basket not found"));
		List<Item> remaining = new ArrayList<>(basket.getItems());
		List<ItemDTO> items = basketDetails.getItems();
		if (items != null) {
			for (ItemDTO dto : items) {
				if (dto.getId() == 0) {
					basket.addItem(ItemDTO.toEntity(dto));
				} else {
					Item item = basket.getItems().stream()
							.filter(i -> i.getId() == dto.getId())
							.findFirst().orElseThrow(() -> new ResourceNotFoundException("Item not found"));
					item.setName(dto.getName());
					item.setQuantity(dto.getQuantity());
					if (dto.getPrice() != null) {
						item.setPrice(dto.getPrice());
					}
					remaining.remove(item);
				}
			}
		}
		remaining.forEach(basket::removeItem);
		basketRepository.flush();
		return BasketDTO.fromEntity(basket);
	}

	public BasketDTO addItem(Long basketId, ItemDTO dto) {
		Basket basket = basketRepository.findById(basketId)
				.orElseThrow(() -> new ResourceNotFoundException("Basket not found"));
		basket.addItem(ItemDTO.toEntity(dto));
		basketRepository.flush();
		return BasketDTO.fromEntity(basket);
	}

	public void deleteBasket(Long id) {
		Basket basket = basketRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Basket not found"));
		basketRepository.delete(basket);
	}
}
