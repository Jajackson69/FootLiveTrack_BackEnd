package com.footlivetrack.demo.controller;

import com.footlivetrack.demo.domain.User;
import com.footlivetrack.demo.dto.BalanceOperationDTO;
import com.footlivetrack.demo.dto.BalanceResponseDTO;
import com.footlivetrack.demo.dto.DepositRequestDTO;
import com.footlivetrack.demo.exception.ErrorResponse;
import com.footlivetrack.demo.exception.ResourceNotFoundException;
import com.footlivetrack.demo.exception.ValidationException;
import com.footlivetrack.demo.service.interfaces.BalanceService;
import com.footlivetrack.demo.validation.BalanceValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/balance")
@RequiredArgsConstructor
public class BalanceController {

    private final BalanceService balanceService;
    private final BalanceValidator balanceValidator;

    @PostMapping("/add")
    public ResponseEntity<?> addFunds(@RequestBody BalanceOperationDTO dto) {
        try {
            // Validate the amount
            balanceValidator.validateDepositAmount(dto.amount());
            
            User updated = balanceService.addFunds(dto.userId(), dto.amount());
            return ResponseEntity.ok(new BalanceResponseDTO(updated.getBalance()));
        } catch (ValidationException ex) {
            return ResponseEntity.badRequest()
                .body(new ErrorResponse(HttpStatus.BAD_REQUEST.value(), ex.getMessage()));
        } catch (ResourceNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(HttpStatus.NOT_FOUND.value(), ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Failed to add funds: " + ex.getMessage()));
        }
    }

    @PostMapping("/withdraw")
    public ResponseEntity<?> withdrawFunds(@RequestBody BalanceOperationDTO dto) {
        try {
            // Get current balance to validate withdrawal amount
            double currentBalance = balanceService.getBalance(dto.userId());
            
            // Validate the withdrawal amount
            balanceValidator.validateWithdrawalAmount(dto.amount(), currentBalance);
            
            User updated = balanceService.withdrawFunds(dto.userId(), dto.amount());
            return ResponseEntity.ok(new BalanceResponseDTO(updated.getBalance()));
        } catch (ValidationException ex) {
            return ResponseEntity.badRequest()
                .body(new ErrorResponse(HttpStatus.BAD_REQUEST.value(), ex.getMessage()));
        } catch (ResourceNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(HttpStatus.NOT_FOUND.value(), ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Failed to withdraw funds: " + ex.getMessage()));
        }
    }

    @GetMapping("/{userId}")
    public ResponseEntity<?> getBalance(@PathVariable Long userId) {
        try {
            double balance = balanceService.getBalance(userId);
            return ResponseEntity.ok(new BalanceResponseDTO(balance));
        } catch (ResourceNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(HttpStatus.NOT_FOUND.value(), ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Failed to get balance: " + ex.getMessage()));
        }
    }

    @PostMapping("/deposit")
    public ResponseEntity<?> depositWithPaymentMethod(@RequestBody DepositRequestDTO dto) {
        try {
            // Validate the deposit amount
            balanceValidator.validateDepositAmount(dto.getAmount());
            
            return balanceService.depositWithPaymentMethod(dto.getUserId(), dto.getPaymentMethodId(), dto.getAmount())
                    .map(user -> ResponseEntity.ok(new BalanceResponseDTO(user.getBalance())))
                    .orElseThrow(() -> new ValidationException("Invalid payment method or user"));
        } catch (ValidationException ex) {
            return ResponseEntity.badRequest()
                .body(new ErrorResponse(HttpStatus.BAD_REQUEST.value(), ex.getMessage()));
        } catch (ResourceNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(HttpStatus.NOT_FOUND.value(), ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Failed to process deposit: " + ex.getMessage()));
        }
    }




}
