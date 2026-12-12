package com.wajba.api.users.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "user_address")
@Builder
public class UserAddress
{
    @Id
    @GeneratedValue(strategy=GenerationType.SEQUENCE, generator = "user_address_id_generator")
    @SequenceGenerator(name = "user_address_id_generator", sequenceName="user_address_id_generator", allocationSize = 50)
    private Long id;
    @Column(name = "address_line")
    private String addressLine;
    private String street;
    private String district;
    private String flat;
    @Column(name = "house_number")
    private String houseNumber;
}
