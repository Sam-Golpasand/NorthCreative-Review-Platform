import { Link, Outlet, useLocation } from "react-router-dom"
import { LayoutGrid, Settings, LogOut } from "lucide-react"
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
} from "../ui/sidebar"

const items = [
  { title: "Projects", icon: LayoutGrid, url: "/projects" },
  { title: "Settings", icon: Settings, url: "/settings" },
];

export default function ProjectsLayout() {
    const location = useLocation()

  return (
    <SidebarProvider
      className="
        [--sidebar:#191919]
        [--sidebar-foreground:#FFFFFF]
        [--sidebar-accent:#38342D]
        [--sidebar-accent-foreground:#F3DDAA]
        [--sidebar-border:#383838]
      "
    >
      <Sidebar collapsible="offcanvas">
        <SidebarHeader className="px-5 py-6">
            {/* Logo */}
          <div className="flex items-center gap-3">
            <div className="flex size-9 items-center justify-center rounded-lg bg-[#F3DDAA] font-bold text-[#191919]">
              NCE
            </div>
            <div className="text-xs font-semibold leading-tight text-white">
              <p>North Creative</p>
              <p>People</p>
            </div>
          </div>
        </SidebarHeader>

        <SidebarContent>
          <SidebarGroup>
            <SidebarGroupLabel>Workspace</SidebarGroupLabel>
            <SidebarGroupContent>
              <SidebarMenu>
                {items.map((item) => (
                  <SidebarMenuItem key={item.title}>
                    <SidebarMenuButton render={<Link to={item.url} />} isActive={location.pathname == item.url}>
                      <item.icon />
                      <span>{item.title}</span>
                    </SidebarMenuButton>
                  </SidebarMenuItem>
                ))}
              </SidebarMenu>
            </SidebarGroupContent>
          </SidebarGroup>
        </SidebarContent>

        <SidebarFooter className="px-5 py-5">
            {/* Sign out */}
            <Link
              to="/auth/login"
              className="flex items-center gap-3 rounded-lg px-3 py-2 text-sm text-[#CCCCCC] transition-colors hover:bg-[#38342D] hover:text-[#F3DDAA]"
            >
              <LogOut className="size-4" />
              <span>Sign out</span>
            </Link>

          {/* User profile */}
          <div className="border-t border-white/10 pt-4">
            <p className="mb-3 text-[10px] uppercase tracking-wider text-[#A0A0A0]">
              Signed in as
            </p>
            <div className="flex items-center gap-3">
              <div className="flex size-9 items-center justify-center rounded-full bg-[#F3DDAA] text-xs font-semibold text-[#191919]">
                UN
              </div>
              <div>
                <p className="text-sm font-medium text-white">
                  User Name
                </p>
                <p className="text-xs text-[#A0A0A0]">
                  Role
                </p>
              </div>
            </div>
          </div>

        </SidebarFooter>
      </Sidebar>

      <SidebarInset>
        <header className="flex h-14 shrink-0 items-center gap-2 border-b px-4">
          <SidebarTrigger />
          <h1 className="text-sm font-medium">Projects</h1>
        </header>
        <Outlet />
      </SidebarInset>
    </SidebarProvider>
  );
}
