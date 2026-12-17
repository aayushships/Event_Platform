package com.dev.Event_Platform.repositories;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.dev.Event_Platform.domain.entities.TicketValidation;


@Repository
public interface TicketValidationRepository extends JpaRepository<TicketValidation,UUID>{

}
