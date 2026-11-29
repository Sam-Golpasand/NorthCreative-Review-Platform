import { ArrowRight, Film } from "lucide-react"
import { Link } from "react-router-dom"
import { Separator } from "./ui/separator"
import { Card } from "./ui/card"
import type { Project } from "@/types/project"

export function ProjectCard({ project }: { project: Project }) {
  const hasVideo = project.latestVersion !== null

  return (
    <Card className="group w-full gap-0 overflow-hidden rounded-2xl border-brand-line py-0 transition-shadow hover:shadow-md">
      <div className="p-5">
        <div className="flex items-start gap-4">
          <div className="flex size-11 shrink-0 items-center justify-center rounded-xl bg-brand text-brand-accent">
            <Film className="size-5" />
          </div>

          <div className="min-w-0 flex-1">
            <h3
              className="truncate text-base font-semibold text-brand"
              title={project.title}
            >
              {project.title}
            </h3>

            <p className="mt-1 text-xs text-brand-muted">
              {hasVideo
                ? `Current version: ${project.latestVersion}`
                : "No video uploaded yet"}
            </p>
          </div>
        </div>
      </div>

      <Separator className="bg-brand-line" />

      <div className="flex items-center justify-between px-5 py-3">
        <span className="inline-flex items-center gap-1.5 text-xs font-medium text-brand-muted">
          <span
            aria-hidden="true"
            className={`size-1.5 rounded-full ${hasVideo ? "bg-green-600" : "bg-brand-line"}`}
          />
          {hasVideo ? "Ready for review" : "Awaiting upload"}
        </span>

        <Link
          to={`/projects/${project.id}`}
          className="inline-flex items-center gap-1 whitespace-nowrap text-sm font-semibold text-brand-link transition-colors hover:text-brand"
        >
          Open project
          <ArrowRight className="size-4 transition-transform group-hover:translate-x-0.5" />
        </Link>
      </div>
    </Card>
  )
}
