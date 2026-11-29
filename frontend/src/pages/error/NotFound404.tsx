import { Link } from "react-router-dom"

import { Button } from "@/components/ui/button"

export default function NotFound404() {
  return (
    <main className="flex min-h-screen items-center justify-center bg-brand-canvas px-6 py-10">
      <div className="flex max-w-sm flex-col items-center gap-4 text-center">
        <p className="text-6xl font-bold text-brand">404</p>

        <h1 className="text-xl font-semibold text-brand">Page not found</h1>

        <p className="text-sm text-brand-muted">
          The page you are looking for does not exist or has been moved.
        </p>

        <Button
          render={<Link to="/projects" />}
          className="mt-2 bg-brand text-brand-accent hover:bg-brand-hover"
        >
          Back to start
        </Button>
      </div>
    </main>
  )
}
