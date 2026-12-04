package com.example.spacecatsmarket.persistence;

import com.example.spacecatsmarket.domain.Order;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.*;

public interface OrderRepository extends JpaRepository<Order, Long> {
    @EntityGraph(attributePaths = {"items", "catNames"})
    Optional<Order> findByOrderNumber(UUID number);

    interface Bestseller {
        String getProductId();
        long getUnits();
    }

    @Query("""
        select line.productId as productId, sum(line.quantity) as units
        from Order o join o.items line where o.createdAt >= :since
        group by line.productId order by sum(line.quantity) desc, line.productId
        """)
    List<Bestseller> bestsellers(java.time.Instant since);
}
