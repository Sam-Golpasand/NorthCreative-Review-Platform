import { ArrowRight, Play } from "lucide-react"

import { Card } from "./ui/card"
import { Separator } from "./ui/separator"

export function ProjectCard() {
  return (
    <Card className="mx-auto w-full max-w-sm gap-0 overflow-hidden rounded-2xl py-0">
      {/* Thumbnail placeholder — swap for an <img> later */}
      <div className="p-3">
        <div className="relative aspect-[16/10] w-full overflow-hidden rounded-xl bg-muted">
          {/* Example once you have a picture:
          <img
            src="/thumbnails/autumn-campaign.jpg"
            alt="Autumn campaign"
            className="size-full object-cover"
          />
          */}

          <div className="absolute inset-0 flex items-center justify-center">
            <span className="flex size-14 items-center justify-center rounded-full bg-white shadow-md">
              <Play className="size-6 fill-violet-600 text-violet-600" />
            </span>
          </div>
        </div>
      </div>

      {/* Title + meta */}
      <div className="flex flex-col gap-1 px-4 pt-1">
        <h3 className="text-lg font-bold text-foreground">How AI is fucking ass</h3>
        <p className="text-sm text-muted-foreground">
          Main brand film · 03:45 · v2
        </p>
      </div>

      <Separator className="my-3" />

      {/* Action */}
      <div className="flex items-center justify-end px-4 pb-4">
        <a
          href="#"
          className="inline-flex items-center gap-1 text-sm font-semibold text-violet-600 transition-colors hover:text-violet-700"
        >
          Open project
          <ArrowRight className="size-4" />
        </a>
      </div>
    </Card>
  )
}
