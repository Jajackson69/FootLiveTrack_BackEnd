# FootLiveTrack Validation System

This package contains validation utilities for the FootLiveTrack application. The validation system is designed to provide consistent error handling and validation across the application.

## Overview

The validation system consists of several components:

1. **Validator Classes**: Specialized classes for validating different domain objects
2. **Custom Exceptions**: Specific exception types for validation and resource errors
3. **Global Exception Handler**: Centralized error handling for consistent API responses

## Validator Classes

### UserValidator

Validates user-related data such as:
- Email format and availability
- Password strength
- Name requirements

### MatchValidator

Validates match-related data such as:
- Team names
- Match time (ensuring it's not in the past)
- Odds values

### BalanceValidator

Validates balance operations such as:
- Deposit amounts (must be positive and within limits)
- Withdrawal amounts (must be positive and not exceed current balance)
- Bet amounts (must be positive and not exceed current balance)

### PaymentMethodValidator

Validates payment method data such as:
- Card number format and validity
- Cardholder name
- Expiry date format and validity
- Billing address

## Exception Types

### ValidationException

Thrown when input data fails validation rules. This results in a 400 Bad Request response.

### ResourceNotFoundException

Thrown when a requested resource cannot be found. This results in a 404 Not Found response.

## How to Use

1. **In Service Layer**: Inject the appropriate validator and use it to validate domain objects before processing

```java
@Service
public class SomeService {
    private final SomeValidator validator;
    
    // Constructor injection
    
    public void someOperation(SomeObject obj) {
        // Validate the object
        validator.validateSomeObject(obj);
        
        // If validation passes, continue with operation
        // ...
    }
}
```

2. **In Controllers**: Use try-catch blocks to handle exceptions and return appropriate responses

```java
@RestController
public class SomeController {
    
    @PostMapping("/some-endpoint")
    public ResponseEntity<?> someEndpoint(@RequestBody SomeDTO dto) {
        try {
            // Process request
            return ResponseEntity.ok(result);
        } catch (ValidationException ex) {
            return ResponseEntity.badRequest()
                .body(new ErrorResponse(HttpStatus.BAD_REQUEST.value(), ex.getMessage()));
        } catch (ResourceNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(HttpStatus.NOT_FOUND.value(), ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), 
                    "Unexpected error: " + ex.getMessage()));
        }
    }
}
```

## Benefits

- **Consistent Error Handling**: All validation errors are handled in a consistent way
- **Separation of Concerns**: Validation logic is separated from business logic
- **Improved User Experience**: Clear error messages help users understand what went wrong
- **Code Reusability**: Validation logic can be reused across different parts of the application
