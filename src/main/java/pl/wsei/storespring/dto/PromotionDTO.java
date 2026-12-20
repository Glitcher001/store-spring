package pl.wsei.storespring.dto;

import pl.wsei.storespring.model.Promotion;

import java.math.BigDecimal;

public class PromotionDTO {

	private long id;
	private BigDecimal percentage;

	public static PromotionDTO fromEntity(Promotion promotion) {
		PromotionDTO dto = new PromotionDTO();
		dto.id = promotion.getId();
		dto.percentage = promotion.getPercentage();
		return dto;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public BigDecimal getPercentage() {
		return percentage;
	}

	public void setPercentage(BigDecimal percentage) {
		this.percentage = percentage;
	}
}
