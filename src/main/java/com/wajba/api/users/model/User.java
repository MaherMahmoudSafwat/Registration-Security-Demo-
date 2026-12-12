package com.wajba.api.users.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.time.LocalDateTime;

@Entity
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "users")
@Builder
/**
 * Identity row ({@code users} table): email, phone, verification flag and role.
 * The password is NOT here (see {@link Password}) and the public data is in {@link UserProfile}.
 * Ids come from a sequence that grows by 50 per fetch; {@code allocationSize = 50} must match the
 * Liquibase sequence, otherwise ids collide.
 */
public class User
{
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "users_id_generator")
    @SequenceGenerator(name="users_id_generator", sequenceName="users_id_generator",allocationSize=50)
    private Long id;
    @Column(unique = true, nullable = false)
    private String email;
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    @Column(name = "is_verified")
    @Builder.Default
    private Boolean isVerified=false;
    @Column(name = "phone_number", length = 20)
    private String phoneNumber;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_type_id",nullable = false)
    private UserType userType;
}
