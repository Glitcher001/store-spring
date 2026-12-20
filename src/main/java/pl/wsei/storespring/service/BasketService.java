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
		if (!basketRepository.existsById(id)) {
			throw new ResourceNotFoundException("Basket not found");
		}
		BigDecimal value = itemRepository.sumValue(id);
		return new BasketValueDTO(id, value == null ? BigDecimal.ZERO : value);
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
