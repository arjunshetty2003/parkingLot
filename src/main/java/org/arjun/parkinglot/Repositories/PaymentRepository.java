package org.arjun.parkinglot.Repositories;

import org.arjun.parkinglot.Enums.PaymentStatus;
import org.arjun.parkinglot.Models.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByTicketId(Long ticketId);

    boolean existsByTicketIdAndPaymentStatus(
            Long ticketId,
            PaymentStatus paymentStatus
    );


    @Query("""
        SELECT COALESCE(SUM(p.amount), 0)
        FROM Payment p
        WHERE p.ticket.id = :ticketId
        AND p.paymentStatus = :status
        """)
    BigDecimal getTotalPaidAmount(
            @Param("ticketId") Long ticketId,
            @Param("status") PaymentStatus paymentStatus
    );
}
