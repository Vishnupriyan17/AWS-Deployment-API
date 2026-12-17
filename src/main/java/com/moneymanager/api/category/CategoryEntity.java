package com.moneymanager.api.category;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "category", uniqueConstraints = @UniqueConstraint(columnNames = {"userId", "type", "name"}))
public class CategoryEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CategoryType type;

    private String color;

    public CategoryEntity(Long userId, String name, CategoryType type, String color) {
        this.userId = userId;
        this.name = name;
        this.type = type;
        this.color = color;
    }
}
