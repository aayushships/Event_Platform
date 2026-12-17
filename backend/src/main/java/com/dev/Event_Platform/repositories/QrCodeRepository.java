package com.dev.Event_Platform.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.dev.Event_Platform.domain.entities.QrCode;
import com.dev.Event_Platform.domain.entities.QrCodeStatusEnum;


@Repository
public interface QrCodeRepository extends JpaRepository<QrCode,UUID>{
    Optional<QrCode> findByTicketIdAndTicketPurchaserId(UUID ticketId,UUID ticketPurchaseId);
    Optional<QrCode> findByIdAndStatus(UUID id,QrCodeStatusEnum status);

}
