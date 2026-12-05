# bookteria
The bookteria project, a book social network

## Local configuration

Set these environment variables before starting the services:

| Variable | Service | Purpose |
| --- | --- | --- |
| `JWT_SIGNER_KEY` | identity-service | JWT signing secret; use a securely generated value of at least 64 bytes |
| `MYSQL_PASSWORD` | identity-service | Local MySQL database password |
| `NEO4J_PASSWORD` | profile-service | Local Neo4j database password |
| `BREVO_API_KEY` | notification-service | Brevo email API key |

Keep credentials outside the repository. Spring Boot services read these variables from the process environment.
