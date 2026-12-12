package com.wajba.api.users.model;

import jakarta.persistence.*;
import lombok.*;

/**
 * Public profile ({@code user_profile}): username, loyalty points and the delivery address.
 * {@code @Version} gives optimistic locking: two simultaneous updates of the same profile cannot silently
 * overwrite each other. {@code cascade = ALL} on the address means saving the profile also saves the address.
 */
@Entity
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "user_profile")
@Builder
public class UserProfile
{
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "user_profile_id_generator")
    @SequenceGenerator(name = "user_profile_id_generator", sequenceName = "user_profile_id_generator", allocationSize = 50)
    private Long id;
    @Column(unique = true, nullable = false)
    private String username;
    @Column(name = "loyalty_points")
    @Builder.Default
    private Integer loyaltyPoints = 0;
    @Version
    @Column(name = "version")
    private Long version;
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;
    @OneToOne(fetch = FetchType.LAZY, optional = false, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "user_address_id", nullable = false)
    private UserAddress address;
}
