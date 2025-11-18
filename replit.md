# Booking Platform - Spring Boot Application

## Overview
A comprehensive booking platform (similar to Booking.com) built with Spring Boot 3.x. This modular monolithic application provides all features of a modern booking system including user authentication, property management, bookings, payments, and reviews.

## Project Architecture

### Tech Stack
- **Backend**: Spring Boot 3.2.0 with Java 17
- **Database**: PostgreSQL (via Replit)
- **Security**: Spring Security with JWT authentication
- **Email**: Spring Mail (configured for SendGrid/SMTP)
- **Payment**: Stripe integration
- **Caching**: Redis support (optional)
- **API Documentation**: SpringDoc OpenAPI (Swagger)

### Core Features
1. **User Management**
   - Registration with email verification
   - Login with JWT tokens
   - Password reset functionality
   - Role-based access control (USER, PROPERTY_OWNER, ADMIN)

2. **Property Management**
   - CRUD operations for properties
   - Advanced search and filtering (location, price, guests, rating)
   - Property amenities and photos
   - Owner-based property management

3. **Booking System**
   - Create, confirm, and cancel bookings
   - Availability checking with date overlap validation
   - Confirmation codes
   - Booking history

4. **Payment Processing**
   - Stripe payment integration
   - Payment tracking and confirmation
   - Automatic booking confirmation on payment

5. **Review System**
   - Property reviews and ratings
   - Multiple rating categories (cleanliness, location, value)
   - Automatic property rating calculation

6. **Notification Service**
   - Email verification
   - Password reset emails
   - Booking confirmations
   - Payment receipts

## Project Structure
```
src/main/java/com/booking/
├── BookingPlatformApplication.java (Main application class)
├── entity/                (Domain entities)
│   ├── User.java
│   ├── Property.java
│   ├── Booking.java
│   ├── Payment.java
│   └── Review.java
├── repository/            (Data access layer)
├── service/               (Business logic)
├── controller/            (REST API endpoints)
├── dto/                   (Data transfer objects)
├── security/              (JWT & Security configuration)
└── exception/             (Global exception handling)
```

## API Endpoints

### Authentication (`/api/auth`)
- POST `/register` - Register new user
- POST `/login` - Authenticate user
- GET `/verify-email` - Verify email
- POST `/forgot-password` - Request password reset
- POST `/reset-password` - Reset password

### Properties (`/api/properties`)
- POST `/` - Create property (authenticated)
- PUT `/{id}` - Update property (owner only)
- GET `/{id}` - Get property details
- GET `/` - List all available properties
- GET `/my-properties` - Get owner's properties
- GET `/search` - Advanced search with filters
- DELETE `/{id}` - Delete property (owner only)

### Bookings (`/api/bookings`)
- POST `/` - Create booking (authenticated)
- POST `/{id}/confirm` - Confirm booking
- POST `/{id}/cancel` - Cancel booking
- GET `/{id}` - Get booking details
- GET `/` - Get user's bookings
- GET `/confirmation/{code}` - Get by confirmation code

### Reviews (`/api/reviews`)
- POST `/` - Create review (authenticated)
- PUT `/{id}` - Update review (owner only)
- GET `/property/{propertyId}` - Get property reviews
- GET `/my-reviews` - Get user's reviews
- DELETE `/{id}` - Delete review (owner only)

### Payments (`/api/payments`)
- POST `/booking/{bookingId}` - Create payment
- POST `/{id}/confirm` - Confirm payment
- GET `/booking/{bookingId}` - Get payment details

## Database Schema
The application uses PostgreSQL with JPA/Hibernate for ORM. Tables are auto-created based on entity annotations:
- `users` - User accounts and authentication
- `properties` - Property listings
- `bookings` - Booking records
- `payments` - Payment transactions
- `reviews` - Property reviews
- Supporting tables for amenities and photos

## Configuration
Main configuration in `application.yml`:
- Database connection (uses Replit PostgreSQL environment variables)
- JWT secret and expiration
- Mail server settings
- Stripe API keys
- Server port (5000, bound to 0.0.0.0)

## Running the Application
The application runs on port 5000 and is accessible via the Replit webview. Maven builds and runs the Spring Boot application automatically through the configured workflow.

## API Documentation
Swagger UI is available at: `http://[replit-url]/swagger-ui.html`
API docs: `http://[replit-url]/api-docs`

## Recent Changes
- Initial project setup (2025-11-18)
- Complete implementation of all core features
- Modular architecture with clean separation of concerns
- JWT-based security with role-based access control
- Email integration for notifications
- Stripe payment integration

## User Preferences
- Spring Boot with Java 17
- Modular monolithic architecture (instead of microservices for Replit compatibility)
- RESTful API design
- Comprehensive email authentication system
