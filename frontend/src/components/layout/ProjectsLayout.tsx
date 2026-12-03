import { Link, Outlet, useLocation } from "react-router-dom"
import { useEffect, useState } from "react"
import { LayoutGrid, LogOut } from "lucide-react"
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
import { getCurrentUser, logout } from "@/api/client";
import type { User } from "@/types/auth"
import { getErrorMessage, showErrorToast } from "@/utils/toast";

const items = [
  { title: "Projects", icon: LayoutGrid, url: "/projects" },
  // { title: "Settings", icon: Settings, url: "/settings" }, until we find something to fill it with
];

export default function ProjectsLayout() {
  const location = useLocation()
  const [user, setUser] = useState<User | null>(null)

  useEffect(() => {
    getCurrentUser()
      .then(setUser)
      .catch((error: unknown) => {
        console.error("Failed to load account details:", error)
        showErrorToast(
          "Couldn't load account details",
          getErrorMessage(error, "Please refresh the page and try again.")
        )
      })
  }, [])

  async function handleLogout() {
    try {
      await logout();
    } catch (error) {
      console.error("Failed to sign out:", error)
      showErrorToast(
        "Couldn't sign out",
        getErrorMessage(error, "Please try again.")
      )
    }
  }

  return (
    <SidebarProvider
      className="
        [--sidebar:var(--brand)]
        [--sidebar-foreground:#FFFFFF]
        [--sidebar-accent:var(--brand-hover)]
        [--sidebar-accent-foreground:var(--brand-accent)]
        [--sidebar-border:rgb(255_255_255/0.12)]
      "
    >
      <Sidebar collapsible="offcanvas">
        <SidebarHeader className="px-5 py-6">
            {/* Logo */}
          <div className="flex items-center gap-3">
            <div className="flex size-9 items-center justify-center rounded-lg bg-brand-accent font-bold text-brand">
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
              className="flex items-center gap-3 rounded-lg px-3 py-2 text-sm text-white/70 transition-colors hover:bg-brand-hover hover:text-brand-accent"
            >
              <LogOut className="size-4" />
              <button onClick={handleLogout}>
                <span>Sign out</span>
              </button>
            </Link>

          {/* User profile */}
          <div className="border-t border-white/10 pt-4">
            <p className="mb-3 text-[10px] uppercase tracking-wider text-white/50">
              Signed in as
            </p>
            <div className="flex items-center gap-3">
              <div className="flex size-9 items-center justify-center rounded-full bg-brand-accent text-xs font-semibold text-brand">
                {user?.email.charAt(0).toUpperCase() ?? "?"}
              </div>
              <div className="min-w-0">
                <p className="text-sm font-medium text-white">
                  <span className="block truncate">{user?.email ?? "Loading account…"}</span>
                </p>
                <p className="text-xs text-white/50">
                  {user?.role
                    ? user.role.charAt(0) + user.role.slice(1).toLowerCase()
                    : ""}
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
        <Outlet context={user} />
      </SidebarInset>
    </SidebarProvider>
  );
}
