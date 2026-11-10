import { ProjectCard } from "../../components/ProjectCard"

export default function Projects() {
  return (
    <div className="grid grid-cols-3 gap-4 m-4">
        <ProjectCard />
        <ProjectCard />
        <ProjectCard />
        <ProjectCard />
    </div>
  );
}
