package com.wajba.api.users.model;

import jakarta.persistence.*;
import lombok.*;

/**
 * Stores only the BCrypt hash of the password ({@code passwords} table), kept apart from {@link User}
 * so ordinary user queries never load it. One row per user.
 */

@Entity
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "passwords")
@Builder
public class Password
{
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "passwords_id_generator")
    @SequenceGenerator(name = "passwords_id_generator", sequenceName = "passwords_id_generator", allocationSize = 50)
    private Long id;
    @Column(name = "password_hash",nullable = false)
    private String passwordHash;
    @OneToOne(fetch= FetchType.LAZY)
    @JoinColumn(name = "user_id",nullable = false, unique = true)
    private User user;
}
