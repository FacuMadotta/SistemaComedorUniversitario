package ar.uba.fi.ingsoft1.product_example.menu;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByClientId(Long clientId);

    @Query("SELECT new ar.uba.fi.ingsoft1.product_example.menu.ProductConsumptionDTO(menu.name, SUM(VALUE(m))) " +
            "FROM Order o " +
            "JOIN o.menuQuantities m, " +
            "Menu menu " +
            "WHERE menu.id = KEY(m) " +
            "AND o.status = :status " +
            "AND o.dateOrdered >= COALESCE(:from, o.dateOrdered) " +
            "AND o.dateOrdered <= COALESCE(:to, o.dateOrdered) " +
            "GROUP BY menu.name " +
            "ORDER BY SUM(VALUE(m)) DESC")
    List<ProductConsumptionDTO> getProductConsumptionReport(
            @Param("status") OrderStatus status,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to
    );

    @Query("SELECT new ar.uba.fi.ingsoft1.product_example.menu.PeriodDemandDTO(CAST(o.dateOrdered AS STRING), COUNT(o)) " +
           "FROM Order o " +
           "WHERE o.status = :status " +
            "AND o.dateOrdered >= COALESCE(:from, o.dateOrdered) " +
            "AND o.dateOrdered <= COALESCE(:to, o.dateOrdered) " +
           "GROUP BY o.dateOrdered " +
           "ORDER BY o.dateOrdered ASC")
    List<PeriodDemandDTO> getDemandByDay(
            @Param("status") OrderStatus status,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to
    );

    @Query("SELECT new ar.uba.fi.ingsoft1.product_example.menu.PeriodDemandDTO(CAST(FUNCTION('date_part', 'hour', o.timeOrdered) AS STRING), COUNT(o)) " +
            "FROM Order o " +
            "WHERE o.status = :status " +
            "AND o.dateOrdered >= COALESCE(:from, o.dateOrdered) " +
            "AND o.dateOrdered <= COALESCE(:to, o.dateOrdered) " +
            "GROUP BY FUNCTION('date_part', 'hour', o.timeOrdered) " +
            "ORDER BY FUNCTION('date_part', 'hour', o.timeOrdered) ASC")
    List<PeriodDemandDTO> getDemandByHour(
            @Param("status") OrderStatus status,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to
    );
}
