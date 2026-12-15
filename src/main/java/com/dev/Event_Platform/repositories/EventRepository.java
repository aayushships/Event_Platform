package com.dev.Event_Platform.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.dev.Event_Platform.domain.entities.Event;

@Repository
public interface EventRepository extends JpaRepository<Event,UUID>{
    Page<Event> findByOrganizerId(UUID organizerId,Pageable Pageable);
    Optional<Event> findByOrganizerIdAndId(UUID organizerId,UUID id);

    
}

