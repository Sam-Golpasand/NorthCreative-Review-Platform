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
import { FolderOpen } from "lucide-react";
import { useEffect, useState } from "react";
import { Button } from "@/components/ui/button";
import { Label } from "@/components/ui/label";
import { Input } from "@/components/ui/input";
import { Field, FieldGroup } from "@/components/ui/field"
import { useNavigate } from "react-router-dom";

export default function Projects() {
  const [projects, setProjects] = useState<Project[]>([])
  const navigate = useNavigate()

  useEffect(() => {
    (async () => {
    setProjects(await fetchProjects())
    })()
    console.log("we are here")
  }, [])

  async function handleProjectCreate(e: any) {
    e.preventDefault()

    console.log("we are here in the create projet")
    try {
      const form = e.currentTarget
        const project: Project = await createProject((form.elements.namedItem("projectname") as HTMLInputElement).value)

    navigate(`/projects/${project.id}`)
    } catch (e) {
      console.error(e)
    }
  }

  return (
    <>
      <div>
        <Dialog>
          <DialogTrigger render={<Button variant="outline">Create project</Button>} />
          <DialogContent className="sm:max-w-sm">
            <form onSubmit={handleProjectCreate} className="grid gap-4">
              <DialogHeader>
                <DialogTitle>Create new Project!</DialogTitle>
                <DialogDescription>
                  Here you can create a project where you can upload a video to get it reviewed by a customer!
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
                <Button type="submit">Create Project</Button>
              </DialogFooter>
            </form>
          </DialogContent>
        </Dialog>
      </div>

      <div className="grid grid-cols-3 gap-4 m-4">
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
    </>
  )
}
