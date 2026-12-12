package com.wajba.api.users.model;

import com.wajba.api.users.enums.UserRole;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "user_type")
@Builder
public class UserType
{
    @Id
    @GeneratedValue(strategy=GenerationType.SEQUENCE, generator = "user_type_id_generator")
    @SequenceGenerator(name = "user_type_id_generator", sequenceName = "user_type_id_generator",allocationSize = 50)
    private Long id;
    @Enumerated(EnumType.STRING)
    @Column(name = "type_name", nullable = false, unique = true)
    private UserRole typeName;
}
