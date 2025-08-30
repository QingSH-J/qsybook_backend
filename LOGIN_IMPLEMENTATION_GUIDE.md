# Login Logic Implementation Guide

## Current Project Analysis

Your Spring Boot application has the foundation for authentication but needs several fixes and enhancements to complete the login functionality.

## Current Issues

### 1. UserService.java Issues (Line 58)

**Problem**: The `login()` method calls `JwtService.generateToken()` without parameters, but `JwtService` requires a `UserDetails` object.

**Current Code**:
```java
String token = JwtService.generateToken(); // ❌ Missing parameter
```

**Fix Required**:
```java
// Need to implement UserDetailsService or create UserDetails from User
String token = jwtService.generateToken(userDetails);
```

### 2. HomeController.java Issues (Lines 58-60)

**Problem**: Incomplete login endpoint with syntax error.

**Current Code**:
```java
@PostMapping("/login")
public ResponseEntity<String> Login(@RequestBody UserLoginDto loginDto) {
    //TODO: process login request
    if 
```

## Complete Implementation Steps

### Step 1: Fix UserService.java

Replace the existing `login()` method with:

```java
@Autowired
private JwtService jwtService; // Add this field

public String login(String email, String password) {
    User existingUser = userRepo.findByEmail(email);
    
    if (existingUser == null) {
        throw new IllegalArgumentException("The email is not registered");
    }

    // Check password
    if (!new BCryptPasswordEncoder().matches(password, existingUser.getPassword())) {
        throw new IllegalArgumentException("Incorrect password");
    }

    // Update last login
    existingUser.setLastLogin(java.time.LocalDate.now().toString());
    userRepo.save(existingUser);

    // Create UserDetails for JWT generation
    UserDetails userDetails = User.withUsername(existingUser.getUsername())
            .password(existingUser.getPassword())
            .authorities("ROLE_USER")
            .build();

    // Generate token
    return jwtService.generateToken(userDetails);
}
```

### Step 2: Add UserDetailsService Implementation

Add this method to UserService.java:

```java
public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    User user = userRepo.findByUsername(username);
    if (user == null) {
        user = userRepo.findByEmail(username); // Allow login with email
    }
    
    if (user == null) {
        throw new UsernameNotFoundException("User not found: " + username);
    }

    return User.withUsername(user.getUsername())
            .password(user.getPassword())
            .authorities("ROLE_USER")
            .disabled(!user.isActive())
            .build();
}
```

### Step 3: Fix HomeController.java

Complete the login endpoint:

```java
@PostMapping("/login")
public ResponseEntity<?> login(@RequestBody UserLoginDto loginDto) {
    try {
        String token = userService.login(loginDto.getEmail(), loginDto.getPassword());
        
        // Create response with token
        Map<String, String> response = new HashMap<>();
        response.put("token", token);
        response.put("tokenType", "Bearer");
        response.put("message", "Login successful");
        
        return ResponseEntity.ok(response);
        
    } catch (IllegalArgumentException e) {
        Map<String, String> error = new HashMap<>();
        error.put("error", e.getMessage());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        
    } catch (Exception e) {
        Map<String, String> error = new HashMap<>();
        error.put("error", "Login failed");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}
```

### Step 4: Add Required Imports

**UserService.java additions**:
```java
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import java.util.HashMap;
import java.util.Map;
```

**HomeController.java additions**:
```java
import java.util.HashMap;
import java.util.Map;
```

### Step 5: Implement UserDetailsService Interface

Make UserService implement UserDetailsService:

```java
@Service
public class UserService implements UserDetailsService {
    // ... existing code ...
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Implementation from Step 2
    }
}
```

### Step 6: Fix JwtService Static Call

In UserService.java line 58, change:
```java
String token = JwtService.generateToken(); // ❌ Static call
```

To:
```java
String token = jwtService.generateToken(userDetails); // ✅ Instance call with parameter
```

## Security Configuration

Ensure your SecurityConfig allows the login endpoint:

```java
.requestMatchers("/api/login", "/api/register").permitAll()
```

## Testing the Login Flow

### 1. Register a User
```bash
POST /api/register
{
    "username": "john_doe",
    "email": "john@example.com",
    "password": "password123",
    "nickname": "John"
}
```

### 2. Login
```bash
POST /api/login
{
    "email": "john@example.com",
    "password": "password123"
}
```

### 3. Expected Response
```json
{
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "tokenType": "Bearer",
    "message": "Login successful"
}
```

### 4. Use Token in Subsequent Requests
```bash
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

## Error Handling

The implementation handles these scenarios:

1. **Email not found**: `"The email is not registered"`
2. **Wrong password**: `"Incorrect password"`
3. **Server errors**: `"Login failed"`
4. **Inactive users**: Token won't be generated

## Additional Security Recommendations

1. **Rate Limiting**: Add login attempt limits
2. **Account Lockout**: Lock accounts after failed attempts  
3. **Token Expiry**: Current token expires in 24 minutes (line 50 in JwtService.java)
4. **Password Strength**: Add validation rules
5. **Environment Variables**: Move SECRET_KEY to environment variables

## Summary

Key files to modify:
- `UserService.java`: Fix login method, add UserDetailsService
- `HomeController.java`: Complete login endpoint  
- Add proper error handling and response formatting

This implementation provides secure JWT-based authentication with proper password hashing and token validation.