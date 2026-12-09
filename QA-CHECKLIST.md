# Release QA checklist

- [x] Frontend production build succeeds.
- [x] Passwords are BCrypt-hashed before storage.
- [x] Public registration cannot create an admin.
- [x] Resource ownership is checked on the backend.
- [x] Request acceptance decrements quantity inside a transaction.
- [x] Completed impact numbers come from completed handovers.
- [x] Published stories require explicit consent.
- [ ] Run backend tests with Maven and MySQL.
- [ ] Verify the Gemini response against a configured API key.
- [ ] Test the complete handover journey in a browser with two accounts.
