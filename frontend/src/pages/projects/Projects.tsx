import { ProjectCard } from "@/components/ProjectCard"
import type { Project } from "@/types/project";

export default function Projects() {


  const projects: Project[] = [
    {
      name: "man idk",
      versionNumber: 3,
      videoLength: "03:20",
      projectId: 3, //Maybe this is a UUID i dont remember and it doesnt really matter for this test.
    },
    {
      name: "My project",
      versionNumber: 2,
      videoLength: "32:20",
      projectId: 7, //Maybe this is a UUID i dont remember and it doesnt really matter for this test.
    },
    {
      name: "The ad for some stuff i dont remmeber what ad though i am just testing long titles",
      versionNumber: 3,
      videoLength: "23:20",
      projectId: 5, //Maybe this is a UUID i dont remember and it doesnt really matter for this test.
    },
    {
      name: "Final project type shit",
      versionNumber: 3,
      videoLength: "00:25",
      projectId: 1, //Maybe this is a UUID i dont remember and it doesnt really matter for this test.
    },
  ]

  return (
    <div className="grid grid-cols-3 gap-4 m-4">

        {projects.map((project: Project, i) => (
          <ProjectCard key={i} {...project}/>
        ))}
    </div>
  );
}
