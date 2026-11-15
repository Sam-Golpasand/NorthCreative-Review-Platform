import { fetchProjects } from "@/api/project";
import { ProjectCard } from "@/components/ProjectCard"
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
import {
  Field,
  FieldGroup,
} from "@/components/ui/field"

export default function Projects() {
  const [projects, setProjects] = useState<Project[]>([])

  useEffect(() => {
    (async () => {
    setProjects(await fetchProjects())
    })()
    console.log("we are here")
  }, [])

  function handleProjectCreate() {

    // not merged yet
    // TODO
  }


  return (
    <>
    <div>
   <Dialog>
      <form onSubmit={handleProjectCreate}>
        <DialogTrigger render={<Button variant="outline">Create project</Button>} />
        <DialogContent className="sm:max-w-sm">
          <DialogHeader>
            <DialogTitle>Create new Project!</DialogTitle>
            <DialogDescription>
              Here you can create a project where you can upload a video to get it reviewed by a customer!
            </DialogDescription>
          </DialogHeader>
          <FieldGroup>
            <Field>
              <Label htmlFor="project-name">Project name</Label>
              <Input id="project-name" name="project-name"/>
            </Field>
          </FieldGroup>
          <DialogFooter>
            <DialogClose render={<Button variant="outline">Cancel</Button>} />
            <Button type="submit">Create Project</Button>
          </DialogFooter>
        </DialogContent>
      </form>
    </Dialog>

    </div>
    <div className="grid grid-cols-3 gap-4 m-4">

      
      {projects.length == 0 ? (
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
      ) : 
        projects.map((project: Project, i) => (
          <ProjectCard key={i} {...project}/>
        ))}
    </div>
    </>
  );
}
