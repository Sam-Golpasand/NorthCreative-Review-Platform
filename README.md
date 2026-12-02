## HELLO GUYS

This is Sam. Here’s our project. It’s split into two parts: frontend and backend. The backend is built with Spring Boot, and we’re using JDBC for the database (so no findById() magic—just pure SQL).

To run the project, start by running:
Bash
```bash
mvn spring-boot:run
```
Make sure your terminal is in the root working directory—the path should end with `editingplatform/`.

Next, open a new terminal, navigate into the frontend/ folder, and run:
```Bash

pnpm run dev
```
NOTE: Remember to run `pnpm i` first so you have all the dependencies installed.

This will spin up the React frontend server on port 5173. If you open the local link, the ping API should be up and running.

A quick note on JavaScript (actually TypeScript): it can be a bit frustrating to deal with at first, but building this in plain JS would be super impractical. If you run into compile errors, just ask an AI to help spot any type issues. We'll also need well-documented API endpoints showing what's available—we'll keep those in a separate .ts file, which I'll get set up. As for styling in React, we’re using Tailwind, a CSS utility framework that uses classes instead of writing separate CSS files. I’ll set that up too. It’s gonna be great.

For the SQL database, we’re going with either SQLite or MariaDB. It’s not set up yet, but we’ll get that sorted soon.
