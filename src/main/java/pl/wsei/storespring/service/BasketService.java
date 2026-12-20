package pl.wsei.storespring.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.wsei.storespring.dto.BasketDTO;
import pl.wsei.storespring.dto.BasketValueDTO;
import pl.wsei.storespring.dto.ItemDTO;
import pl.wsei.storespring.exception.ResourceNotFoundException;
import pl.wsei.storespring.model.Basket;
import pl.wsei.storespring.model.Item;
import pl.wsei.storespring.repository.BasketRepository;
import pl.wsei.storespring.repository.ItemRepository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class BasketService {

	private final BasketRepository basketRepository;
	private final ItemRepository itemRepository;

	@Autowired
	public BasketService(BasketRepository basketRepository, ItemRepository itemRepository) {
		this.basketRepository = basketRepository;
		this.itemRepository = itemRepository;
	}

	public BasketDTO createBasket(BasketDTO basketDto) {
		Basket basket = basketRepository.save(new Basket());
		updateItems(basket, basketDto.getItems());
		return BasketDTO.fromEntity(basket);
	}

	@Transactional(readOnly = true)
	public BasketDTO getBasketById(Long id) {
		return BasketDTO.fromEntity(basketRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Basket not found")));
	}

	@Transactional(readOnly = true)
	public List<BasketDTO> getAllBaskets() {
		return basketRepository.findAll().stream().map(BasketDTO::fromEntity).toList();
	}

	@Transactional(readOnly = true)
	public BasketValueDTO getBasketValue(Long id) {
		Basket basket = basketRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Basket not found"));
		BigDecimal value = basket.getItems().stream()
				.map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
				.reduce(BigDecimal.ZERO, BigDecimal::add);
		return new BasketValueDTO(basket.getId(), value);
	}

	public BasketDTO updateBasket(Long id, BasketDTO basketDetails) {
		Basket basket = basketRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Basket not found"));
		updateItems(basket, basketDetails.getItems());
		return BasketDTO.fromEntity(basket);
	}

	public void deleteBasket(Long id) {
		Basket basket = basketRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Basket not found"));
		updateItems(basket, List.of());
		basketRepository.delete(basket);
	}

	private void updateItems(Basket basket, List<ItemDTO> itemDtos) {
		List<Item> items = new ArrayList<>();
		if (itemDtos != null) {
			for (ItemDTO itemDto : itemDtos) {
				if (itemDto == null) {
					throw new ResourceNotFoundException("Item not found");
				}
				Item item = itemRepository.findById(itemDto.getId())
						.orElseThrow(() -> new ResourceNotFoundException("Item not found"));
				if (!items.contains(item)) {
					items.add(item);
				}
			}
		}

		for (Item item : basket.getItems()) {
			if (!items.contains(item)) {
				item.setBasket(null);
			}
		}
		for (Item item : items) {
			item.setBasket(basket);
		}
		basket.setItems(items);
	}
}
