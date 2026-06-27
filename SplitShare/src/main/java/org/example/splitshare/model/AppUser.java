package org.example.splitshare.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "app_users")
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Ime je obavezno.")
    @Size(max = 60, message = "Ime može imati najviše 60 znakova.")
    @Column(nullable = false, length = 60)
    private String firstName;

    @NotBlank(message = "Prezime je obavezno.")
    @Size(max = 60, message = "Prezime može imati najviše 60 znakova.")
    @Column(nullable = false, length = 60)
    private String lastName;

    @NotBlank(message = "Email je obavezan.")
    @Email(message = "Unesite ispravnu email adresu.")
    @Size(max = 120, message = "Email može imati najviše 120 znakova.")
    @Column(nullable = false, unique = true, length = 120)
    private String email;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }
}
