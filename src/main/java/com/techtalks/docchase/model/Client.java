
package com.techtalks.docchase.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "clients")
@Getter
@Setter
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, unique = true, length = 190)
    private String email;

    @Column(length = 30)
    private String phone;

    @Column(name = "company_name", length = 150)
    private String companyName;

    public void setPhone(String phone) {
        if (phone != null && !phone.isBlank()
                && !phone.matches("^\\+?[0-9]{7,15}$")) {
            throw new IllegalArgumentException(
                "Phone number must contain digits only (7 to 15 digits)"
            );
        }
        this.phone = phone;
    }
}
