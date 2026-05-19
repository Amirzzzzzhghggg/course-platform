package com.saparovamir.courseplatform.controller;

import com.saparovamir.courseplatform.dto.SaparovAmirPageResponse;
import com.saparovamir.courseplatform.dto.SaparovAmirPaymentRequest;
import com.saparovamir.courseplatform.dto.SaparovAmirPaymentResponse;
import com.saparovamir.courseplatform.entity.SaparovAmirUser;
import com.saparovamir.courseplatform.exception.SaparovAmirAccessDeniedException;
import com.saparovamir.courseplatform.exception.SaparovAmirResourceNotFoundException;
import com.saparovamir.courseplatform.repository.SaparovAmirUserRepository;
import com.saparovamir.courseplatform.service.SaparovAmirPaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Tag(name = "Payments", description = "Payment management")
public class SaparovAmirPaymentController {
    private final SaparovAmirPaymentService paymentService;
    private final SaparovAmirUserRepository userRepository;

    @Operation(summary = "Process payment")
    @ApiResponse(responseCode = "201", description = "Payment processed",
            content = @Content(schema = @Schema(implementation = SaparovAmirPaymentResponse.class)))
    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<SaparovAmirPaymentResponse> processPayment(
                                                                     @Parameter(description = "Payment request")
                                                                     @Valid @RequestBody SaparovAmirPaymentRequest request,
                                                                     @AuthenticationPrincipal UserDetails userDetails) {
        SaparovAmirUser user = getCurrentUser(userDetails);
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.processPayment(request, user.getId()));
    }

    @Operation(summary = "Get my payments")
    @ApiResponse(responseCode = "200", description = "Payment history")
    @GetMapping("/my")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<SaparovAmirPaymentResponse>> getMyPayments(@AuthenticationPrincipal UserDetails userDetails) {
        SaparovAmirUser user = getCurrentUser(userDetails);
        return ResponseEntity.ok(paymentService.getPaymentHistory(user.getId()));
    }

    @Operation(summary = "Get all payments")
    @ApiResponse(responseCode = "200", description = "Payment page")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SaparovAmirPageResponse<SaparovAmirPaymentResponse>> getAllPayments(
            @Parameter(hidden = true)
            Pageable pageable) {
        Page<SaparovAmirPaymentResponse> page = paymentService.getAllPayments(pageable);
        return ResponseEntity.ok(toPageResponse(page));
    }

    private SaparovAmirUser getCurrentUser(UserDetails userDetails) {
        if (userDetails == null) {
            throw new SaparovAmirAccessDeniedException("Unauthorized");
        }
        return userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new SaparovAmirResourceNotFoundException("User not found"));
    }

    private SaparovAmirPageResponse<SaparovAmirPaymentResponse> toPageResponse(Page<SaparovAmirPaymentResponse> page) {
        return SaparovAmirPageResponse.<SaparovAmirPaymentResponse>builder()
                .content(page.getContent())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }
}

