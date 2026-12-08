# HomeFix Now – Provider Test Plan

## Actor
- **Service Provider (Khanh Cao)**

## Test Scenarios

### 1. Create and Update Provider Profile
- **Action:** Create a provider profile (`POST /api/providers`), view it (`GET /api/providers/{id}`), and update its details (`PUT /api/providers/{id}`).
- **Check:** Refresh the page or re-fetch from the API to confirm the changes stay saved.

### 2. Post Repair Services
- **Action:** Add/post repair services with pricing and available time slots for the provider.
- **Check:** Reload and confirm the service details and availability appear properly.

### 3. View Job & Earnings Statistics
- **Action:** Open the provider view showing service requests/jobs and earnings statistics.
- **Check:** Confirm counts and totals match the saved data after refreshing.

### 4. Reply to Customer Reviews
- **Action:** Submit or view a customer review and post/update a reply as the provider.
- **Check:** Reload and verify the reply is saved and displayed.