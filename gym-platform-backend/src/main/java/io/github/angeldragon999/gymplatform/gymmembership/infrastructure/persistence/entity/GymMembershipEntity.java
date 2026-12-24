package io.github.angeldragon999.gymplatform.gymmembership.infrastructure.persistence.entity;

import io.github.angeldragon999.gymplatform.gymmembership.domain.GymMembershipRole;
import io.github.angeldragon999.gymplatform.gymmembership.domain.GymMembershipStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;


import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "gym_membership", schema = "fitora")
public class GymMembershipEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "gym_id", nullable = false, updatable = false)
    private UUID gymId;

    @Column(name = "identity_id", nullable = false, updatable = false)
    private UUID identityId;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 30)
    private GymMembershipRole role;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private GymMembershipStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected GymMembershipEntity() {}

    public GymMembershipEntity(UUID id, UUID gymId, UUID identityId, GymMembershipRole role, GymMembershipStatus status) {
        this.id = Objects.requireNonNull(id);
        this.gymId = Objects.requireNonNull(gymId);
        this.identityId = Objects.requireNonNull(identityId);
        this.role = Objects.requireNonNull(role);
        this.status = Objects.requireNonNull(status);
    }

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();

        this.createdAt = now;
    }

    public UUID getId() {
        return id;
    }

    public UUID getGymId() {
        return gymId;
    }

    public UUID getIdentityId() {
        return identityId;
    }

    public GymMembershipRole getRole() {
        return role;
    }

    public GymMembershipStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
