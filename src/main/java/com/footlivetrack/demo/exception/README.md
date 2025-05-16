# FootLiveTrack Error Handling System

This package contains the error handling components for the FootLiveTrack application. The system provides a standardized way to handle exceptions and return consistent error responses to clients.

## Overview

The error handling system consists of several components:

1. **Custom Exception Classes**: Specific exception types for different error scenarios
2. **Error Response Model**: A standardized format for error responses
3. **Global Exception Handler**: Centralized exception handling for the entire application

## Components

### Custom Exception Classes

#### ValidationException

Thrown when input data fails validation rules. This results in a 400 Bad Request response.

Example usage:
```java
if (email == null || !email.contains("@")) {
    throw new ValidationException("Invalid email format");
}
```

#### ResourceNotFoundException

Thrown when a requested resource cannot be found. This results in a 404 Not Found response.

Example usage:
```java
User user = repository.findById(id)
    .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
```

### Error Response Model

The `ErrorResponse` class provides a standardized format for error responses, including:
- HTTP status code
- Error message
- Timestamp

### Global Exception Handler

The `GlobalExceptionHandler` class uses Spring's `@RestControllerAdvice` to catch exceptions thrown from anywhere in the application and convert them to appropriate HTTP responses.

It handles:
- Validation exceptions (400 Bad Request)
- Resource not found exceptions (404 Not Found)
- Other unexpected exceptions (500 Internal Server Error)
- Spring validation errors from `@Valid` annotations

## Benefits

- **Consistent Error Responses**: All errors follow the same format, making it easier for clients to handle them
- **Centralized Error Handling**: No need to write try-catch blocks in every controller method
- **Improved API Documentation**: Clear error responses make it easier to document the API
- **Better User Experience**: Detailed error messages help users understand what went wrong

## How It Works

1. An exception is thrown in a service or controller
2. The `GlobalExceptionHandler` catches the exception
3. The handler creates an appropriate `ErrorResponse` based on the exception type
4. The response is returned to the client with the appropriate HTTP status code

## Example Response

```json
{
  "status": 400,
  "message": "Email is already registered",
  "timestamp": "2025-05-15T12:34:56.789Z"
}
```
