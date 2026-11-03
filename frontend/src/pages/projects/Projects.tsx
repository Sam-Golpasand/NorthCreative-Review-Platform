import { FolderOpen, Settings } from "lucide-react";
import { Link } from "react-router-dom";
import { ProjectCard } from "../../components/ProjectCard"
import {
  Sidebar,
  SidebarContent,
  SidebarFooter,
  SidebarGroup,
  SidebarGroupContent,
  SidebarGroupLabel,
  SidebarHeader,
  SidebarInset,
  SidebarMenu,
  SidebarMenuButton,
  SidebarMenuItem,
  SidebarProvider,
  SidebarTrigger,
} from "../../components/ui/sidebar";

const items = [
  { title: "Projects", icon: FolderOpen, isActive: true },
  { title: "Settings", icon: Settings },
];

export default function Projects() {
  return (
    <SidebarProvider>
      <Sidebar collapsible="offcanvas">
        <SidebarHeader className="px-3 py-2 text-sm font-semibold">
          Editing Platform
        </SidebarHeader>

        <SidebarContent>
          <SidebarGroup>
            <SidebarGroupLabel>Workspace</SidebarGroupLabel>
            <SidebarGroupContent>
              <SidebarMenu>
                {items.map((item) => (
                  <SidebarMenuItem key={item.title}>
                    <SidebarMenuButton isActive={item.isActive}>
                      <item.icon />
                      <span>{item.title}</span>
                    </SidebarMenuButton>
                  </SidebarMenuItem>
                ))}
              </SidebarMenu>
            </SidebarGroupContent>
          </SidebarGroup>
        </SidebarContent>

        <SidebarFooter>
          <SidebarMenu>
            <SidebarMenuItem>
                <Link to={"/auth/login"}>
              <SidebarMenuButton
                className="text-muted-foreground hover:text-foreground"
              >
                    <span>Sign out</span>
              </SidebarMenuButton>
                </Link>
            </SidebarMenuItem>
          </SidebarMenu>
        </SidebarFooter>
      </Sidebar>

      <SidebarInset>
        <header className="flex h-14 shrink-0 items-center gap-2 border-b px-4">
          <SidebarTrigger />
          <h1 className="text-sm font-medium">Projects</h1>
        </header>

        <div className="grid grid-cols-3 gap-4 m-4">
                <ProjectCard />
                <ProjectCard />
                <ProjectCard />
                <ProjectCard />
        </div>
      </SidebarInset>
    </SidebarProvider>
  );
}
