-- Run manually by a trusted operator after registering the account.
-- Replace the email before executing; this never runs during public signup.
UPDATE users SET role='ADMIN' WHERE email='replace-with-admin@example.com';
