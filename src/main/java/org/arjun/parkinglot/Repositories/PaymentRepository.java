package org.arjun.parkinglot.Repositories;

import org.arjun.parkinglot.Enums.PaymentStatus;
import org.arjun.parkinglot.Models.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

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

    @Query("""
        SELECT p.ticket.id
        FROM Payment p
        WHERE p.id = :paymentId
        """)
    Optional<Long> findTicketIdByPaymentId(
            @Param("paymentId") Long paymentId
    );

    Optional<Payment> findByTicketIdAndPaymentStatus(
            Long ticketId,
            PaymentStatus paymentStatus
    );

    Optional<Payment> findFirstByTicketIdOrderByIdDesc(Long ticketId);
}
