package com.example.demo.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "swipe_records",
    uniqueConstraints = @UniqueConstraint(columnNames = {"swiper_id", "swiped_id"})
)
public class SwipeRecord {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "swiper_id", nullable = false)
    private User swiper;
    
    @ManyToOne
    @JoinColumn(name = "swiped_id", nullable = false)
    private User swiped;
    
    @Column(name = "is_like", nullable = false)
    private Boolean isLike;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
    
    public SwipeRecord() {}
    
    public SwipeRecord(User swiper, User swiped, Boolean isLike) {
        this.swiper = swiper;
        this.swiped = swiped;
        this.isLike = isLike;
    }
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public User getSwiper() { return swiper; }
    public void setSwiper(User swiper) { this.swiper = swiper; }
    
    public User getSwiped() { return swiped; }
    public void setSwiped(User swiped) { this.swiped = swiped; }
    
    public Boolean getIsLike() { return isLike; }
    public void setIsLike(Boolean isLike) { this.isLike = isLike; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}