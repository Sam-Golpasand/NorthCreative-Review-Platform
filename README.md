# Video Review Platform

Editing Platform is a collaborative video review application split into a Spring Boot backend and a React frontend. It supports projects, invites, role-based access, video review, comments and markers, and Cloudflare R2-backed file storage.

## Tech Stack

Backend: Java 25, Spring Boot, Spring Security, Spring Data JPA
Database: H2 (file-backed by default)
Frontend: React 19, TypeScript, Vite, Tailwind CSS
Storage: Cloudflare R2 via the AWS S3-compatible API
Video processing: FFmpeg and FFprobe

## Prerequisites

Java 25
Maven (or use the included Maven Wrapper)
Node.js and pnpm
FFmpeg and FFprobe on the system `PATH` for video compression
A Cloudflare R2 account and bucket for storage features

## Configuration

We use .env for our enviourment variables.

```dotenv
R2_ACCOUNT_ID=your-account-id
R2_ACCESS_KEY_ID=your-access-key-id
R2_SECRET_ACCESS_KEY=your-secret-access-key
R2_BUCKET=your-bucket-name
```
Do note that i have included the .env file for the final submission. Wouldn't normally do this but for the sake of the submission, this was easiest.

The H2 database is stored in `data/productiondb`, and video cleanup is disabled by default.


## Running Locally

From the project root, start the backend:

```bash
./mvnw spring-boot:run
```

On Windows, use `mvnw.cmd spring-boot:run`. The backend runs on port `8080` by default.

In a second terminal, install the frontend dependencies and start Vite:

```bash
cd frontend
pnpm install
pnpm run dev
```

Open the local URL shown by Vite (normally `http://localhost:5173`). Vite proxies `/api` requests to the backend at `http://localhost:8080`.

The H2 console is available at `http://localhost:8080/h2-console` when the backend is running.
