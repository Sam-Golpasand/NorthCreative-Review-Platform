import { ArrowRight, Play } from "lucide-react"
import { Separator } from "./ui/separator"
import { Card } from "./ui/card"
import type { Project } from "@/types/project"

export function ProjectCard(project: Project) {
  return (
    <Card className="mx-auto w-full max-w-sm gap-0 overflow-hidden rounded-2xl py-0">
      {/* Thumbnail placeholder — swap for an <img> later */}
      <div className="p-3">
        <div className="relative aspect-16/10 w-full overflow-hidden rounded-xl bg-muted">
          {/* Example once you have a picture:
          <img
            src="/thumbnails/autumn-campaign.jpg"
            alt="Autumn campaign"
            className="size-full object-cover"
          />
          */}

          {/* Play button */}
          <div className="absolute inset-0 flex items-center justify-center">
            <div className="flex size-14 items-center justify-center rounded-full bg-brand-accent text-white shadow-lg">
                <Play className="ml-1 size-6 fill-current" />
              </div>
            </div>
        </div>
      </div>

      {/* Title + meta */}
      <div className="flex flex-col gap-1 px-4 pt-1">
        <h3 className="text-lg font-bold text-foreground">{project.title}</h3>
        <p className="text-sm text-muted-foreground">
          {/* Main brand film · {project.videoLength} · v{project.versionNumber} */}
        </p>
      </div>

      <Separator className="my-3" />

      {/* Action */}
      <div className="flex items-center justify-end px-4 pb-4">
        <a
          href={`projects/customer/${project.id}`}
          className="inline-flex items-center gap-1 whitespace-nowrap text-sm font-semibold text-brand-link hover:text-brand"
          >
          Open project
          <ArrowRight className="size-4" />
        </a>
      </div>
    </Card>
  )
}
