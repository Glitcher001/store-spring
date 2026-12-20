package pl.wsei.storespring.dto;

import java.math.BigDecimal;

public class BasketValueDTO {

	private final long basketId;
	private final BigDecimal value;

	public BasketValueDTO(long basketId, BigDecimal value) {
		this.basketId = basketId;
		this.value = value;
	}

	public long getBasketId() {
		return basketId;
	}

	public BigDecimal getValue() {
		return value;
	}
}
