import type { ProjectViewProps } from "@/types/project"
import { ArrowLeft } from "lucide-react"
import { Link } from "react-router-dom"
import ProjectMembers from "@/components/project-review/ProjectMembers"
import ProjectReview from "@/components/project-review/ProjectReview"

import {
    Empty,
    EmptyDescription,
    EmptyHeader,
    EmptyTitle,
} from "@/components/ui/empty"

export default function ProjectCustomer(project: ProjectViewProps) {
    const latestVersion = project.latestVersion
    const hasVideo = latestVersion !== null

    return (
    <main className="min-w-0 flex-1 bg-brand-canvas px-5 py-8 md:px-8">
      <div className="mx-auto max-w-7xl">

        {/* Back to projects */}
        <Link
          to="/projects"
          replace
          className="mb-6 inline-flex items-center gap-2 text-sm text-brand-link hover:underline"
        >
          <ArrowLeft className="size-4" />
          Back to projects
        </Link>

        {/* Project header */}
        <div className="mb-6 flex flex-wrap items-center justify-between gap-4">
          <div>
            <h1 className="text-3xl font-bold text-brand">
            {project.title}
            </h1>

            <p className="mt-1 text-sm text-brand-muted">
              Version {project.latestVersion} · Customer review
            </p>
          </div>
        </div>
        {hasVideo ? (
            <ProjectReview
                projectId={project.id}
                versionNo={latestVersion}
                members={project.members}
                currentUserEmail={project.currentUserEmail}
            />
        ) : (
            <section className="min-w-0 space-y-4">
                    <Empty className="min-h-100 border">
                        <EmptyHeader>
                            <EmptyTitle>No video yet</EmptyTitle>

                            <EmptyDescription>
                                Wait for an editor to upload a video.
                            </EmptyDescription>
                        </EmptyHeader>
                    </Empty>
                <ProjectMembers members={project.members} />
            </section>
        )}
      </div>
    </main>
  )
}