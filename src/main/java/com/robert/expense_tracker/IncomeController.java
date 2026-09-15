package com.robert.expense_tracker;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;
import jakarta.validation.Valid;

// Every method here takes an Authentication parameter, which Spring Security populates from
// the SecurityContext that JwtAuthenticationFilter filled in. Because that filter stores the
// email as the principal, authentication.getName() IS the logged-in user's email - the only
// place the owner ever comes from.
//
// No security configuration is needed for these routes: SecurityConfig ends with
// .anyRequest().authenticated(), so /api/income/** already requires a valid Bearer token.
@RestController
@RequestMapping("/api/income")
public class IncomeController {

    private final IncomeService incomeService;

    public IncomeController(IncomeService incomeService) {
        this.incomeService = incomeService;
    }

    // @Valid is what actually triggers the annotations on IncomeRequest. Without it they are
    // silently ignored. A failure is thrown as MethodArgumentNotValidException, which
    // GlobalExceptionHandler already turns into a 400 listing each bad field.
    @PostMapping
    public IncomeResponse createIncome(@Valid @RequestBody IncomeRequest request, Authentication authentication) {
        Income income = incomeService.createIncome(request, authentication.getName());
        return new IncomeResponse(income);
    }

    @GetMapping
    public List<IncomeResponse> getIncome(@RequestParam(required = false) Integer year,
                                           @RequestParam(required = false) Integer month,
                                           Authentication authentication) {
        return incomeService.getIncomeForUser(authentication.getName(), year, month).stream()
                .map(IncomeResponse::new)
                .collect(Collectors.toList());
    }

    @GetMapping("/summary/months")
    public List<IncomeMonthlySummaryResponse> getMonthlySummaries(Authentication authentication) {
        return incomeService.getMonthlySummariesForUser(authentication.getName());
    }

    @PutMapping("/{id}")
    public ResponseEntity<IncomeResponse> updateIncome(@PathVariable Long id,
                                                        @Valid @RequestBody IncomeRequest request,
                                                        Authentication authentication) {
        Income income = incomeService.updateIncome(id, request, authentication.getName());
        return ResponseEntity.ok(new IncomeResponse(income));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteIncome(@PathVariable Long id, Authentication authentication) {
        incomeService.deleteIncome(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}
