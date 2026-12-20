package pl.wsei.storespring.dto;

import pl.wsei.storespring.model.Item;

import java.math.BigDecimal;

public class ItemDTO {

	private long id;
	private String name;
	private int quantity;
	private BigDecimal price;

	public static ItemDTO fromEntity(Item item) {
		ItemDTO itemDTO = new ItemDTO();
		itemDTO.id = item.getId();
		itemDTO.name = item.getName();
		itemDTO.quantity = item.getQuantity();
		itemDTO.price = item.getPrice();
		return itemDTO;
	}

	public static Item toEntity(ItemDTO itemDTO) {
		Item item = new Item();
		item.setName(itemDTO.name);
		item.setQuantity(itemDTO.quantity);
		item.setPrice(itemDTO.price);
		return item;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public void setPrice(BigDecimal price) {
		this.price = price;
	}

	public int getQuantity() {
		return quantity;
	}

	public void setQuantity(int quantity) {
		this.quantity = quantity;
	}
}
