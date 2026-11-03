import { Outlet } from "react-router-dom"
import { PencilRuler } from "lucide-react"

export default function AuthLayout() {
  return (
    <div className="flex min-h-screen flex-col bg-background lg:flex-row">
      {/* Left: 20% visual panel (replace the overlay div with a picture later) */}
      <aside className="relative hidden overflow-hidden bg-primary lg:flex lg:w-3/6 lg:flex-col lg:justify-between lg:p-6">
        <div
          aria-hidden
          className="absolute inset-0 bg-[radial-gradient(circle_at_20%_20%,var(--color-primary-foreground)/15,transparent_45%),radial-gradient(circle_at_80%_80%,var(--color-primary-foreground)/10,transparent_50%)]"
        />

        <div className="relative flex items-center gap-2 text-primary-foreground">
          <PencilRuler className="size-5" />
          <span className="text-sm font-medium">Editing Platform</span>
        </div>

        <div className="relative space-y-2 text-primary-foreground">
          <p className="text-lg leading-snug font-medium">
            Write, mark and publish your notes.
          </p>
          <p className="text-xs opacity-70">
            One workspace for every edit you make.
          </p>
        </div>
      </aside>

      {/* Right: 80% form area */}
      <main className="flex flex-1 items-center justify-center p-6 lg:w-3/6">
        <Outlet />
      </main>
    </div>
  )
}
