package com.kovira.rms.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "categories")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String eraFocus;

    @OneToMany(mappedBy = "category")
    private List<Product> products =
            new ArrayList<>();

    public Category() {
    }

    public Category(String name,
                    String eraFocus) {
        this.name = name;
        this.eraFocus = eraFocus;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEraFocus() {
        return eraFocus;
    }

    public void setEraFocus(String eraFocus) {
        this.eraFocus = eraFocus;
    }

    public List<Product> getProducts() {
        return products;
    }

    public void setProducts(
            List<Product> products) {
        this.products = products;
    }
}