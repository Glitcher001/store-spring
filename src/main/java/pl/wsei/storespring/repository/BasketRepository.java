package pl.wsei.storespring.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pl.wsei.storespring.model.Basket;

import java.util.List;
import java.util.Optional;

@Repository
public interface BasketRepository extends JpaRepository<Basket, Long> {

	@Query("select b from Basket b left join fetch b.items left join fetch b.user")
	List<Basket> findAllWithItems();

	Optional<Basket> findByUserId(Long userId);
}
