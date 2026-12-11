package com.dev.Event_Platform.domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TicketType {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id",nullable = false,updatable = false)
    private UUID Id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "price", nullable = false)
  private Double price;

  @Column(name = "description")
  private String description;

  @Column(name = "total_available")
  private Integer totalAvailable;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "event_id")
  private Event event;

  @Builder.Default
  @OneToMany(mappedBy = "ticketType", cascade = jakarta.persistence.CascadeType.ALL)
  private List<Ticket> tickets = new ArrayList<>();

  @CreatedDate
  @Column(name = "created_at", updatable = false, nullable = false)
  private LocalDateTime createdAt;

  @LastModifiedDate
  @Column(name = "updated_at", nullable = false)
  private LocalDateTime updatedAt;

  @Override
  public int hashCode() {
    return Objects.hash(Id, name, price, description, totalAvailable, createdAt, updatedAt);
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj)
        return true;
    if (obj == null)
        return false;
    if (getClass() != obj.getClass())
        return false;
    TicketType other = (TicketType) obj;
    return Objects.equals(Id, other.Id) && Objects.equals(name, other.name) && Objects.equals(price, other.price)
            && Objects.equals(description, other.description) && Objects.equals(totalAvailable, other.totalAvailable)
            && Objects.equals(createdAt, other.createdAt) && Objects.equals(updatedAt, other.updatedAt);
  }

  
    
}
