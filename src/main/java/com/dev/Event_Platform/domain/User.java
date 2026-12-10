package com.dev.Event_Platform.domain;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name="users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    
    @Id
    @Column(name = "id",updatable = false,nullable =false)
    private UUID id;

    @Column(name = "name",nullable = false)
    private String name;

    @Column(name= "email",nullable = false)
    private String email;


    // TODO: Organized events

    // TODO: ATTENDING events

    // TODO: staffing events


    @CreatedDate
    @Column(name = "created_at",updatable = false,nullable = false)
    private LocalDateTime createdAt;


    @LastModifiedBy
    @Column(name="updated_at",nullable = false)
    private LocalDateTime updatedAt;

}
