package com.robert.expense_tracker;

import java.util.List;

// The role chosen at registration (see RegisterRequest.role), each carrying the starter
// category set seeded for a new user of that role (see AuthService.register). Keeping the
// sets here as one constant per role - rather than inline in a method, or an if/else chain
// building a map - means the whole table is readable top-to-bottom, adding or tweaking a
// role's categories is a self-contained change, and the compiler guarantees every constant
// has exactly one starter set.
public enum UserRole {

    STUDENT(List.of(
            new StarterCategory("Food", "utensils"),
            new StarterCategory("Transport", "bus"),
            new StarterCategory("Rent", "home"),
            new StarterCategory("Tuition & Books", "graduation-cap"),
            new StarterCategory("Subscriptions", "repeat"),
            new StarterCategory("Leisure", "gamepad-2"),
            new StarterCategory("Health", "heart-pulse")
    )),

    PROFESSIONAL(List.of(
            new StarterCategory("Groceries", "shopping-cart"),
            new StarterCategory("Rent/Mortgage", "home"),
            new StarterCategory("Transport", "car"),
            new StarterCategory("Utilities", "plug"),
            new StarterCategory("Dining Out", "utensils"),
            new StarterCategory("Subscriptions", "repeat"),
            new StarterCategory("Health", "heart-pulse"),
            new StarterCategory("Savings", "piggy-bank")
    )),

    FREELANCER(List.of(
            new StarterCategory("Groceries", "shopping-cart"),
            new StarterCategory("Rent", "home"),
            new StarterCategory("Business Expenses", "briefcase"),
            new StarterCategory("Software & Tools", "laptop"),
            new StarterCategory("Transport", "car"),
            new StarterCategory("Taxes Set-aside", "landmark"),
            new StarterCategory("Dining Out", "utensils"),
            new StarterCategory("Health", "heart-pulse")
    )),

    FAMILY(List.of(
            new StarterCategory("Groceries", "shopping-cart"),
            new StarterCategory("Housing", "home"),
            new StarterCategory("Childcare", "baby"),
            new StarterCategory("Transport", "car"),
            new StarterCategory("Utilities", "plug"),
            new StarterCategory("Healthcare", "heart-pulse"),
            new StarterCategory("Education", "graduation-cap"),
            new StarterCategory("Leisure", "gamepad-2")
    )),

    RETIRED(List.of(
            new StarterCategory("Groceries", "shopping-cart"),
            new StarterCategory("Housing", "home"),
            new StarterCategory("Healthcare", "heart-pulse"),
            new StarterCategory("Utilities", "plug"),
            new StarterCategory("Transport", "car"),
            new StarterCategory("Leisure", "gamepad-2"),
            new StarterCategory("Travel", "plane"),
            new StarterCategory("Gifts", "gift")
    )),

    PERSONAL(List.of(
            new StarterCategory("Food", "utensils"),
            new StarterCategory("Transport", "bus"),
            new StarterCategory("Housing", "home"),
            new StarterCategory("Shopping", "shopping-bag"),
            new StarterCategory("Health", "heart-pulse"),
            new StarterCategory("Entertainment", "clapperboard"),
            new StarterCategory("Other", "circle-dashed")
    ));

    private final List<StarterCategory> starterCategories;

    UserRole(List<StarterCategory> starterCategories) {
        this.starterCategories = starterCategories;
    }

    public List<StarterCategory> getStarterCategories() {
        return starterCategories;
    }

    // Case-insensitive lookup with a PERSONAL fallback for a missing or unrecognized value,
    // as required by RegisterRequest.role.
    public static UserRole fromString(String value) {
        if (value == null || value.isBlank()) {
            return PERSONAL;
        }
        try {
            return UserRole.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return PERSONAL;
        }
    }
}
