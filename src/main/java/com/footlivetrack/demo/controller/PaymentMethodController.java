package com.footlivetrack.demo.controller;

import com.footlivetrack.demo.domain.PaymentMethod;
import com.footlivetrack.demo.dto.PaymentMethodRequestDTO;
import com.footlivetrack.demo.dto.PaymentMethodResponseDTO;
import com.footlivetrack.demo.exception.ErrorResponse;
import com.footlivetrack.demo.exception.ResourceNotFoundException;
import com.footlivetrack.demo.exception.ValidationException;
import com.footlivetrack.demo.service.mapper.PaymentMethodMapper;
import com.footlivetrack.demo.service.interfaces.PaymentMethodService;
import com.footlivetrack.demo.validation.PaymentMethodValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/payment-methods")
@RequiredArgsConstructor
public class PaymentMethodController {

    private final PaymentMethodService paymentMethodService;
    private final PaymentMethodValidator paymentMethodValidator;

    @PostMapping
    public ResponseEntity<?> create(@RequestBody PaymentMethodRequestDTO requestDTO) {
        try {
            PaymentMethod paymentMethod = PaymentMethodMapper.toDomain(requestDTO);

            // Validate payment method data
            paymentMethodValidator.validatePaymentMethod(paymentMethod);

            paymentMethodService.save(paymentMethod);
            return ResponseEntity.status(HttpStatus.CREATED).build();
        } catch (ValidationException ex) {
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse(HttpStatus.BAD_REQUEST.value(), ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse(
                            HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Failed to create payment method: " + ex.getMessage()));
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getByUserId(@PathVariable Long userId) {
        try {
            // This will throw ResourceNotFoundException if user doesn't exist
            List<PaymentMethod> methods = paymentMethodService.findByUserId(userId);

            // Check if the user has any payment methods
            if (methods.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new ErrorResponse(
                                HttpStatus.NOT_FOUND.value(),
                                "User with ID " + userId + " has no payment methods"));
            }

            // Convert to response DTOs
            List<PaymentMethodResponseDTO> response = methods.stream()
                    .map(PaymentMethodMapper::toResponseDTO)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(response);
        } catch (ResourceNotFoundException ex) {
            // User not found
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse(HttpStatus.NOT_FOUND.value(), ex.getMessage()));
        } catch (Exception ex) {
            // Other unexpected errors
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse(
                            HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Failed to retrieve payment methods: " + ex.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        try {
            return paymentMethodService.findById(id)
                    .map(PaymentMethodMapper::toResponseDTO)
                    .map(ResponseEntity::ok)
                    .orElseThrow(() -> new ResourceNotFoundException("Payment method", "id", id));
        } catch (ResourceNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse(HttpStatus.NOT_FOUND.value(), ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse(
                            HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Failed to retrieve payment method: " + ex.getMessage()));
        }
    }

    // === NOUVEAU : Update ===
    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @PathVariable Long id,
            @RequestBody PaymentMethodRequestDTO requestDTO) {
        try {
            PaymentMethod toUpdate = PaymentMethodMapper.toDomain(requestDTO);
            paymentMethodValidator.validatePaymentMethod(toUpdate);

            PaymentMethod updated = paymentMethodService.update(id, toUpdate);
            PaymentMethodResponseDTO responseDTO = PaymentMethodMapper.toResponseDTO(updated);
            return ResponseEntity.ok(responseDTO);
        } catch (ResourceNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse(HttpStatus.NOT_FOUND.value(), ex.getMessage()));
        } catch (ValidationException ex) {
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse(HttpStatus.BAD_REQUEST.value(), ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse(
                            HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Failed to update payment method: " + ex.getMessage()));
        }
    }

    // === NOUVEAU : Delete ===
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        try {
            paymentMethodService.deleteById(id);
            return ResponseEntity.noContent().build(); // HTTP 204
        } catch (ResourceNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse(HttpStatus.NOT_FOUND.value(), ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse(
                            HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Failed to delete payment method: " + ex.getMessage()));
        }
    }
}
