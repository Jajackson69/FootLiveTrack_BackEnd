package com.footlivetrack.demo.validation;

import com.footlivetrack.demo.domain.PaymentMethod;
import com.footlivetrack.demo.exception.ValidationException;
import org.springframework.stereotype.Component;

@Component
public class PaymentMethodValidator {

    public void validatePaymentMethod(PaymentMethod paymentMethod) {
        validateCardNumber(paymentMethod.getCardNumber());
        validateCardholderName(paymentMethod.getCardholderName());
        validateExpiryDate(paymentMethod.getExpiryDate());
        validateBillingAddress(paymentMethod.getBillingAddress());
    }
    
    private void validateCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.trim().isEmpty()) {
            throw new ValidationException("Card number is required");
        }
        
        // Basic validation - card number should be numeric and have a valid length
        String digitsOnly = cardNumber.replaceAll("\\D", "");
        if (digitsOnly.length() < 13 || digitsOnly.length() > 19) {
            throw new ValidationException("Card number must be between 13 and 19 digits");
        }
        
        try {
            Long.parseLong(digitsOnly);
        } catch (NumberFormatException e) {
            throw new ValidationException("Card number must contain only digits");
        }
    }
    
    private void validateCardholderName(String cardholderName) {
        if (cardholderName == null || cardholderName.trim().isEmpty()) {
            throw new ValidationException("Cardholder name is required");
        }
        
        if (cardholderName.trim().length() < 3) {
            throw new ValidationException("Cardholder name must be at least 3 characters long");
        }
    }
    
    private void validateExpiryDate(String expiryDate) {
        if (expiryDate == null || expiryDate.trim().isEmpty()) {
            throw new ValidationException("Expiry date is required");
        }
        
        // Check format MM/YY
        if (!expiryDate.matches("^(0[1-9]|1[0-2])/[0-9]{2}$")) {
            throw new ValidationException("Expiry date must be in format MM/YY");
        }
        
        // Parse month and year
        String[] parts = expiryDate.split("/");
        int month = Integer.parseInt(parts[0]);
        int year = Integer.parseInt(parts[1]) + 2000; // Convert to full year
        
        // Check if card is expired
        int currentYear = java.time.Year.now().getValue();
        int currentMonth = java.time.MonthDay.now().getMonthValue();
        
        if (year < currentYear || (year == currentYear && month < currentMonth)) {
            throw new ValidationException("Card has expired");
        }
    }
    
    private void validateBillingAddress(String billingAddress) {
        if (billingAddress == null || billingAddress.trim().isEmpty()) {
            throw new ValidationException("Billing address is required");
        }
        
        if (billingAddress.trim().length() < 10) {
            throw new ValidationException("Billing address must be at least 10 characters long");
        }
    }
}
