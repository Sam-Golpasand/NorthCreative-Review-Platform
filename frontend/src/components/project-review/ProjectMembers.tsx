import { Users } from "lucide-react"
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "@/components/ui/card"

import InviteDialog from "./InviteDialog"
import type { ProjectMember } from "@/types/project"

type ProjectMembersProps = {
  members: ProjectMember[]
  inviteProjectId?: string
}

export default function ProjectMembers({
  members,
  inviteProjectId,
}: ProjectMembersProps) {

  const customers = members.filter(
    (member) => member.role === "CUSTOMER"
  )

  const editors = members.filter(
    (member) => member.role === "EDITOR"
  )
  return (
    <Card>
      <CardHeader>
        <div className="flex items-center justify-between">
          <div>
            <CardTitle>Project members</CardTitle>
            <CardDescription className="mt-1">
              People with access to this project.
            </CardDescription>
          </div>

          <div className="flex items-center gap-3">
            {inviteProjectId && <InviteDialog projectId={inviteProjectId} />}
            <Users className="h-5 w-5 text-muted-foreground" />
          </div>
        </div>
      </CardHeader>

      <CardContent>
        <div className="grid grid-cols-1 gap-6 xl:grid-cols-2">

          <MemberList
            title="Customers"
            members={customers}
          />

          <div className="border-t pt-6 xl:border-l xl:border-t-0 xl:pl-6 xl:pt-0">
            <MemberList
              title="Editors"
              members={editors}
            />
          </div>

        </div>
      </CardContent>
    </Card>
  )
}

function MemberList({
  title,
  members,
}: {
  title: string
  members: ProjectMember[]
  
}) {
  return (
    <div className="min-w-0 space-y-4">

      <div className="flex items-center justify-between">
        <h3 className="text-sm font-semibold">
          {title}
        </h3>

        <span className="text-xs text-muted-foreground">
          {members.length}
        </span>
      </div>

      {members.length === 0 && (
        <p className="text-sm text-muted-foreground">
          No {title.toLowerCase()} yet.
        </p>
      )}

      <div className="space-y-2">
        {members.map((member) => (
          <div
            key={member.id}
            className="flex items-center gap-3 rounded-lg p-2 hover:bg-muted/50"
          >
            <div
              className={`flex h-9 w-9 shrink-0 items-center justify-center rounded-full text-xs font-medium ${
                member.role === "EDITOR"
                  ? "bg-[#F5DFA7] text-[#191919]"
                  : "bg-muted text-foreground"
              }`}
            >
              {member.email.slice(0, 2).toUpperCase()}
            </div>

            <span
              className="min-w-0 truncate text-sm"
              title={member.email}
            >
              {member.email}
            </span>
          </div>
        ))}
      </div>

    </div>
  )
}