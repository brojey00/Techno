package com.market.audioit.dao.entities;

import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Data
@Entity


public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String name;
    @OneToMany(mappedBy = "category",cascade = CascadeType.ALL,fetch = FetchType.LAZY)
    private List<Product> products;
}
