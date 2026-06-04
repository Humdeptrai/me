package com.antidev.be.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@Table(name = "temporary_registrations")
public class TemporaryRegistration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(nullable = false, unique = true)
    String email;

    String userName;
    String gender;
    String password;
    String phone;
    String dateOfBirth;
    String roleName;
    String otp;

    @Column(nullable = false)
    Instant createdAt;
}
