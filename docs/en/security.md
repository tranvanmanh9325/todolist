# Security

- **Passwords**: BCrypt (cost 12); 8–72 characters with upper case, lower case and a digit.
- **Sessions**: short-lived HS256 JWT; rotating refresh tokens stored only as SHA-256 hashes. A password change or reset revokes all refresh tokens.
- **CSRF**: a request carrying the refresh cookie must also send `X-Client: web`, which another origin cannot add without a CORS preflight; the cookie is `SameSite=Strict` too.
- **Token storage**: web keeps the access token in memory and the refresh token in an HttpOnly cookie; Android encrypts it with a Keystore key; iOS uses the Keychain.
- **Password reset**: 6-digit code, hashed, 10 minutes, 5 attempts, 60 s between emails; then a single-use reset token. The answer is the same whether or not the account exists.
- **Rate limit**: 20 requests per minute per client IP and sign-in/reset endpoint.
- **Google account linking**: emails are not verified at registration, so the first Google sign-in (or a password reset) counts as proof. If a password was set before that proof, Google sign-in removes it and ends its sessions.
- **Authorization**: every query is scoped to the signed-in user; other users' ids return 404.
- **Browser**: strict Content-Security-Policy and related headers from nginx.
- **Supply chain**: Dependabot, CodeQL, Trivy image scan, SBOM and provenance on releases.

## Fixed from the previous version
The old `change-password` endpoint accepted an email and a new password with **no verification**, allowing anyone to take over any account. The new flow requires the emailed code. If the old version was ever reachable by others, treat those passwords as compromised. The old database password was committed to Git; do not reuse it.

## Known limits
- The rate limit is in memory, so it is per API instance.
- An access token stays valid for up to 15 minutes after logout or password change.
- Registration reveals whether an email is already registered.
