# Contributing to SmartDispatch

Thanks for helping! Beginners are welcome.

1. Pick an issue and comment that you want to work on it.
2. Fork the repo and create a branch: `git checkout -b feature/short-name`
3. Make a small, focused change and add a test for new behaviour.
4. Run the tests:
   `docker run --rm -v "${PWD}:/app" -w /app maven:3.9-eclipse-temurin-17 mvn test` (PowerShell)
5. Open a pull request that explains what changed and why, and links the issue.

## Rules
- Never commit API keys, passwords or `.env` files.
- Schema changes go in a new Flyway file (`V2__name.sql`). Never edit an applied one.
- Be respectful and constructive.
