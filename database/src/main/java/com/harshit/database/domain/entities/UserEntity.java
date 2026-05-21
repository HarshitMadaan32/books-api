package com.harshit.database.domain.entities;

import com.harshit.database.domain.Role;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "users")
public class UserEntity {

    @Id
    private String username;

    private String password;

    @Enumerated(EnumType.STRING)
    private Role role;

}
