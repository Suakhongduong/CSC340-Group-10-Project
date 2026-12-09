**Project Name:** HomeFix Now — Group 10  
**Version:** 1.0  
**Date:** December 9, 2026  
**Purpose:** Test and demonstrate the customer workflows, including saving and retrieving information from the database.

## Actors
- Customer C1: A homeowner who needs a leaking sink repaired.
- Service S1: Plumbing repair.

## Use Cases

#### 1. Customer: US-1 — Create and modify profile
1. C1 creates a customer account and enters their contact information.
2. C1 opens their profile, updates their phone number or address, and saves.
3. C1 refreshes the page and verifies that the updated information remains saved.

#### 2. Customer: US-2 — Search for services
1. C1 searches for plumbing services from the homepage.
2. The system displays matching services. C1 searches for an invalid service and verifies that a no-results message appears.

#### 3. Customer: US-3 — Filter service providers
1. C1 selects plumbing and filters providers by price and rating.
2. The system displays providers matching the selected filters.

#### 4. Customer: US-4 — View provider profile
1. C1 selects a plumbing provider and opens the provider profile.
2. C1 views the provider's name, description, service, hourly rate, ratings and reviews.
3. Verify qualifications and availability if supported; these fields require further team verification.

#### 5. Customer: US-5 — Request a quote
1. C1 selects the quote request option, describes the leaking sink, and enters the service address.
2. C1 submits the request and sees a confirmation. The request appears under My Quotes.

#### 6. Customer: US-6 — Accept a quote and schedule an appointment
1. With a quote already available, C1 selects an offered appointment time, accepts the quote, and confirms.
2. The system saves the appointment and removes the accepted quote from active requests.

#### 7. Customer: US-7 — View appointments
1. C1 opens Appointments and verifies that the scheduled service appears under Upcoming.
2. C1 refreshes and verifies that the appointment remains saved. Completed services appear in their own section.

#### 8. Customer: US-8 — Cancel an appointment
1. C1 selects a separate, previously prepared upcoming appointment and clicks Cancel Appointment.
2. C1 confirms cancellation and verifies that the appointment disappears from Upcoming and remains cancelled after refresh.

#### 9. Customer: US-9 — Leave a review
1. Using a prepared completed appointment, C1 selects Leave a Review, chooses a rating from 1 to 5, writes a comment, and submits.
2. C1 verifies the success message and opens the provider's profile to verify the new review and updated average rating.
3. C1 refreshes and verifies that Review Submitted appears and another review cannot be submitted for the same appointment.

#### 10. Customer: US-10 — Return home using logo
1. C1 clicks the HomeFix logo from the Appointments page.
2. Verify that the customer homepage opens.

## CROSS-CUTTING TEST SCENARIOS (Non-Functional Requirements)

### Performance Requirements

**Scenario P1: Service browsing response time**
- **Setup:** Running application with representative provider records.
- **Steps:**
  1. Measure the Services page load using browser developer tools.
  2. Repeat 20 times under typical load.
- **Expected Outcome:** At least 19 of 20 loads complete in under 2 seconds (95%).

**Scenario P2: Availability**
- **Setup:** Deployed application and connected database.
- **Steps:**
  1. Monitor successful application requests at regular intervals over an agreed observation period.
  2. Calculate the percentage of successful checks.
- **Expected Outcome:** At least 99.5% availability. This requires monitoring beyond the live demo.

### Security & Privacy Requirements

**Scenario S1: Customer data protection**
- **Setup:** Two separate test customers and appointments.
- **Steps:**
  1. Attempt to accept another customer's quote or review another customer's appointment.
  2. Verify that unauthorized operations are rejected and records remain unchanged.
- **Expected Outcome:** Unauthorized access and modifications are prevented. Full authentication and authorization require separate verification.

**Scenario S2: Secure communication and input validation**
- **Setup:** Running application with test data.
- **Steps:**
  1. Check HTTPS on the deployed site and encrypted database connection settings without displaying credentials.
  2. Submit invalid input, an unknown appointment ID, and a duplicate review.
- **Expected Outcome:** Connections are encrypted where required; invalid requests return clear errors and do not create invalid records.

### Usability Requirements

**Scenario U1: Customer registration**
- **Setup:** New customer using the application for the first time.
- **Steps:**
  1. Start a timer and complete registration and profile creation.
  2. Verify that the customer can navigate to the homepage.
- **Expected Outcome:** Registration can be completed in under 5 minutes.

**Scenario U2: Appointment booking**
- **Setup:** Customer with an available quote.
- **Steps:**
  1. Start a timer and select an offered appointment time.
  2. Accept the quote and locate the scheduled appointment.
- **Expected Outcome:** Booking can be completed in under 5 minutes with clear feedback.
