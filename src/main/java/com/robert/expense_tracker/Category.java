package com.robert.expense_tracker;

import jakarta.persistence.*;

@Entity
@Table(name = "categories", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "name"}))
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    // Short icon NAME (e.g. "shopping-cart"), never image data. Nullable: existing rows
    // and manually created categories without an icon are still valid.
    private String icon;

    // THE RELATIONSHIP: many categories belong to one user.
    @ManyToOne                              // many Category -> one User
    @JoinColumn(name = "user_id", nullable = false)  // creates the user_id foreign key column
    private User user;

    public Category() {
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

    public String getIcon() {
        return icon;
    }
    public void setIcon(String icon) {
        this.icon = icon;
    }

    public User getUser() {
        return user;
    }
    public void setUser(User user) {
        this.user = user;
    }
}