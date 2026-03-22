package com.balarama.app.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.LinkedHashSet;
import java.util.Set;
import lombok.Data;

@Data
@Entity
@Table(name = "pincode_master",
       uniqueConstraints = {
           @UniqueConstraint(columnNames = "pincode")
       })
public class PincodeMaster {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 10)
    private String pincode;

    @Column(nullable = false)
    private String district;

    @Column(nullable = false)
    private String state;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "pincode_master_areas", joinColumns = @JoinColumn(name = "pincode_master_id"))
    @Column(name = "area_name", nullable = false)
    private Set<String> areas = new LinkedHashSet<>();

    @PrePersist
    @PreUpdate
    private void normalize() {
        if (pincode != null) {
            pincode = pincode.trim();
        }
        if (district != null) {
            district = district.trim();
        }
        if (state != null) {
            state = state.trim();
        }
    }
}
