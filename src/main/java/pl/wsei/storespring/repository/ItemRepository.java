package pl.wsei.storespring.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.wsei.storespring.model.Item;

import java.math.BigDecimal;

@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {

	@Query("select sum(i.price * i.quantity) from Item i where i.basket.id = :basketId")
	BigDecimal sumValue(@Param("basketId") Long basketId);
}
