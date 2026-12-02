import { createProject, fetchProjects } from "@/api/project";
import { ProjectCard } from "@/components/ProjectCard";
import { Empty, EmptyDescription, EmptyHeader, EmptyMedia, EmptyTitle } from "@/components/ui/empty";
import {
  Dialog,
  DialogClose,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from "@/components/ui/dialog"
import type { Project } from "@/types/project";
import { FolderOpen, FolderPlus } from "lucide-react";
import { useEffect, useState } from "react";
import { Button } from "@/components/ui/button";
import { Label } from "@/components/ui/label";
import { Input } from "@/components/ui/input";
import { Field, FieldGroup } from "@/components/ui/field"
import { useNavigate } from "react-router-dom";
import { getErrorMessage, showErrorToast } from "@/utils/toast";

export default function Projects() {
  const [projects, setProjects] = useState<Project[]>([])
  const navigate = useNavigate()

  useEffect(() => {
    fetchProjects()
      .then(projects => setProjects(projects))
      .catch((error: unknown) => {
        console.error("Failed to load projects:", error)
        showErrorToast(
          "Couldn't load projects",
          getErrorMessage(error, "Please try again.")
        )
      })
  }, [])

  async function handleProjectCreate(e: any) {
    e.preventDefault()

    const title = (e.currentTarget.elements.namedItem("projectname") as HTMLInputElement).value
    if (!title.trim()) {
      showErrorToast("Project name is required", "Enter a name before creating the project.")
      return
    }
    if (title.trim().length > 255) {
      showErrorToast("Project name is too long", "Use a name with 255 characters or fewer.")
      return
    }

    try {
      const project: Project = await createProject(title)

    navigate(`/projects/${project.id}`)
    } catch (e: unknown) {
      console.error(e)
      showErrorToast(
        "Couldn't create project",
        getErrorMessage(e, "Please check the project name and try again.")
      )
    }
  }

  return (
    <div className="p-4 sm:p-6">
      <div className="mb-6 flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h2 className="text-2xl font-semibold text-brand">Your projects</h2>
          <p className="mt-1 text-sm text-brand-muted">
            Manage your video review projects.
          </p>
        </div>
        <Dialog>
          <DialogTrigger
            render={
              <Button className="bg-brand text-brand-accent hover:bg-brand-hover">
                <FolderPlus />
                Create project
              </Button>
            }
          />
          <DialogContent className="sm:max-w-sm">
            <form onSubmit={handleProjectCreate} className="grid gap-4">
              <DialogHeader>
                <DialogTitle>Create new project</DialogTitle>
                <DialogDescription>
                  Create a project to upload a video for customer review.
                </DialogDescription>
              </DialogHeader>
              <FieldGroup>
                <Field>
                  <Label htmlFor="projectname">Project name</Label>
                  <Input id="projectname" name="projectname" autoComplete="off" />
                </Field>
              </FieldGroup>
              <DialogFooter>
                <DialogClose render={<Button variant="outline">Cancel</Button>} />
                <Button type="submit">Create project</Button>
              </DialogFooter>
            </form>
          </DialogContent>
        </Dialog>
      </div>

      <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-3">
        {projects.length === 0 ? (
          <Empty className="min-h-100 border">
            <EmptyHeader>
              <EmptyMedia variant="icon">
                <FolderOpen />
              </EmptyMedia>
              <EmptyTitle>No projects yet</EmptyTitle>
              <EmptyDescription>
                Your projects will appear here once they are created.
              </EmptyDescription>
            </EmptyHeader>
          </Empty>
        ) : (
          projects.map((project) => (
            <ProjectCard key={project.id} project={project} />
          ))
        )}
      </div>
    </div>
  )
}
