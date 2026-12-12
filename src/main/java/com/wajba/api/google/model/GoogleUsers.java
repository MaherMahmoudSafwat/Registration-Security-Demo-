package com.wajba.api.google.model;

import com.wajba.api.users.model.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "google_users")
public class GoogleUsers
{
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "google_accounts_id_generator")
    @SequenceGenerator(name = "google_accounts_id_generator", sequenceName = "google_accounts_id_generator", allocationSize = 50)
    private Long id;

    @Column(name = "google_subject", nullable = false, unique = true)
    private String googleSubject;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;
}