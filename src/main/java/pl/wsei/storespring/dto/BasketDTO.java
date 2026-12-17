package pl.wsei.storespring.dto;

import pl.wsei.storespring.model.Basket;

import java.util.ArrayList;
import java.util.List;

public class BasketDTO {

	private long id;

	private List<ItemDTO> items = new ArrayList<>();

	public static BasketDTO fromEntity(Basket basket) {
		BasketDTO basketDTO = new BasketDTO();
		basketDTO.id = basket.getId();
		basketDTO.items = basket.getItems().stream().map(ItemDTO::fromEntity).toList();
		return basketDTO;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public List<ItemDTO> getItems() {
		return items;
	}

	public void setItems(List<ItemDTO> items) {
		this.items = items;
	}
}
