package pl.wsei.storespring.dto;

import pl.wsei.storespring.model.Basket;

import java.util.ArrayList;
import java.util.List;

public class BasketDTO {

	private long id;

	private List<ItemDTO> items = new ArrayList<>();
	private PromotionDTO promotion;

	public static BasketDTO fromEntity(Basket basket) {
		BasketDTO basketDTO = new BasketDTO();
		basketDTO.id = basket.getId();
		basketDTO.items = basket.getItems().stream().map(ItemDTO::fromEntity).toList();
		if (basket.getPromotion() != null) {
			basketDTO.promotion = PromotionDTO.fromEntity(basket.getPromotion());
		}
		return basketDTO;
	}

	public static Basket toEntity(BasketDTO basketDTO) {
		Basket basket = new Basket();
		if (basketDTO.items != null) {
			basketDTO.items.forEach(item -> basket.addItem(ItemDTO.toEntity(item)));
		}
		return basket;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public PromotionDTO getPromotion() {
		return promotion;
	}

	public List<ItemDTO> getItems() {
		return items;
	}

	public void setItems(List<ItemDTO> items) {
		this.items = items;
	}
}
