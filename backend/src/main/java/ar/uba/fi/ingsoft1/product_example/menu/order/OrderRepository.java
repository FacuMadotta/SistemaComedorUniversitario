package ar.uba.fi.ingsoft1.product_example.menu.order;

import ar.uba.fi.ingsoft1.product_example.menu.dtos.PeriodDemandDTO;
import ar.uba.fi.ingsoft1.product_example.menu.dtos.ProductConsumptionDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.ZonedDateTime;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByClientId(Long clientId);

    @Query("SELECT new ar.uba.fi.ingsoft1.product_example.menu.dtos.ProductConsumptionDTO(menu.name, SUM(VALUE(m))) " +
            "FROM Order o " +
            "JOIN o.menuQuantities m, " +
            "Menu menu " +
            "WHERE menu.id = KEY(m) " +
            "AND o.status = :status " +
            "AND o.timeOrdered >= COALESCE(:from, o.timeOrdered) " +
            "AND o.timeOrdered <= COALESCE(:to, o.timeOrdered) " +
            "GROUP BY menu.name " +
            "ORDER BY SUM(VALUE(m)) DESC")
    List<ProductConsumptionDTO> getProductConsumptionReport(
            @Param("status") OrderStatus status,
            @Param("from") ZonedDateTime from,
            @Param("to") ZonedDateTime to
    );

    @Query("SELECT new ar.uba.fi.ingsoft1.product_example.menu.dtos.PeriodDemandDTO(CAST(FUNCTION('to_char', FUNCTION('timezone', 'America/Argentina/Buenos_Aires', o.timeOrdered), 'YYYY-MM-DD') AS string), COUNT(o)) " +
            "FROM Order o " +
            "WHERE o.status = :status " +
             "AND o.timeOrdered >= COALESCE(:from, o.timeOrdered) " +
             "AND o.timeOrdered <= COALESCE(:to, o.timeOrdered) " +
            "GROUP BY CAST(FUNCTION('to_char', FUNCTION('timezone', 'America/Argentina/Buenos_Aires', o.timeOrdered), 'YYYY-MM-DD') AS string) " +
            "ORDER BY CAST(FUNCTION('to_char', FUNCTION('timezone', 'America/Argentina/Buenos_Aires', o.timeOrdered), 'YYYY-MM-DD') AS string) ASC")
    List<PeriodDemandDTO> getDemandByDay(
            @Param("status") OrderStatus status,
            @Param("from") ZonedDateTime from,
            @Param("to") ZonedDateTime to
    );

    @Query("SELECT new ar.uba.fi.ingsoft1.product_example.menu.dtos.PeriodDemandDTO(CAST(FUNCTION('date_part', 'hour', o.timeOrdered) AS STRING), COUNT(o)) " +
            "FROM Order o " +
            "WHERE o.status = :status " +
            "AND o.timeOrdered >= COALESCE(:from, o.timeOrdered) " +
            "AND o.timeOrdered <= COALESCE(:to, o.timeOrdered) " +
            "GROUP BY FUNCTION('date_part','hour', o.timeOrdered) " +
            "ORDER BY FUNCTION('date_part','hour', o.timeOrdered) ASC")
    List<PeriodDemandDTO> getDemandByHour(
            @Param("status") OrderStatus status,
            @Param("from") ZonedDateTime from,
            @Param("to") ZonedDateTime to
    );
}
