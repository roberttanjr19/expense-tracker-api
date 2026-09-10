package com.robert.expense_tracker;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserService userService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final CategoryService categoryService;

    public AuthService(UserService userService,
                        UserRepository userRepository,
                        PasswordEncoder passwordEncoder,
                        JwtUtil jwtUtil,
                        CategoryService categoryService) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.categoryService = categoryService;
    }

    // @Transactional opens one database transaction for this whole method. Spring wraps
    // the call in a proxy that begins the transaction before the body runs and commits it
    // only if the method returns normally; every repository call made from inside it -
    // including the ones inside categoryService.createCategory(), since Spring's default
    // propagation joins the existing transaction rather than opening a new one - shares
    // that same transaction. So if any single insert fails partway through seeding (or the
    // user insert itself fails), the database rolls back everything: you never end up with
    // a user row that has only 3 of 7 starter categories.
    @Transactional
    public UserResponse register(RegisterRequest request) {
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword()); // hashed inside UserService.createUser

        User saved = userService.createUser(user);

        // Seed this new user's starter categories for their chosen role (defaulting to
        // PERSONAL). Routed through categoryService.createCategory - the exact same method
        // the /api/categories endpoint uses - so ownership assignment and persistence work
        // identically here; the duplicate-name check inside it is a harmless no-op since a
        // brand new user has no categories yet.
        UserRole role = UserRole.fromString(request.getRole());
        for (StarterCategory starter : role.getStarterCategories()) {
            // null budget: starter categories arrive with no spending limit, the user sets
            // their own later via POST/PUT /api/categories.
            categoryService.createCategory(starter.name(), starter.icon(), null, saved.getEmail());
        }

        return new UserResponse(saved);
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        String token = jwtUtil.generateToken(user.getEmail());
        return new AuthResponse(token);
    }
}
