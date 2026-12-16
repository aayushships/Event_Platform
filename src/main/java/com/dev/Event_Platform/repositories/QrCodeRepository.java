package com.dev.Event_Platform.repositories;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.dev.Event_Platform.domain.entities.QrCode;


@Repository
public interface QrCodeRepository extends JpaRepository<QrCode,UUID>{

}
