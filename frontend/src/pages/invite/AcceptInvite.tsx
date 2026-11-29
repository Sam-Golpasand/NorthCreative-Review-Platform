import axios from "axios"
import { useEffect, useState, type ReactNode } from "react"
import { Link, useNavigate, useParams } from "react-router-dom"

import { Button } from "@/components/ui/button"
import {
  Card,
  CardContent,
  CardDescription,
  CardFooter,
  CardHeader,
  CardTitle,
} from "@/components/ui/card"
import { getCurrentUser } from "@/api/client"
import { acceptInvite, getInvite } from "@/api/invite"
import type { User } from "@/types/auth"
import type { Invite } from "@/types/invite"
import { getErrorMessage, showErrorToast } from "@/utils/toast"

const invitePath = (id: string) => `/invite/${id}`

export default function AcceptInvite() {
  const { id } = useParams<{ id: string }>()
  const navigate = useNavigate()

  const [user, setUser] = useState<User | null>(null)
  const [loading, setLoading] = useState(true)
  const [invite, setInvite] = useState<Invite | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [accepting, setAccepting] = useState(false)

  useEffect(() => {
    getCurrentUser()
      .then((data) => setUser(data))
      .catch(() => setUser(null))
      .finally(() => setLoading(false))
  }, [])

  useEffect(() => {
    if (!user || !id) return

    getInvite(id)
      .then((data) => setInvite(data))
      .catch((err) => {
        console.error("Failed to load invite:", err)
        const message = "This invite link is no longer valid."
        setError(message)
        showErrorToast("Invite unavailable", message)
      })
  }, [user, id])

  async function handleAccept() {
    if (!id || !invite) return

    try {
      setAccepting(true)
      setError(null)
      await acceptInvite(id)
      navigate(`/projects/${invite.projectId}`)
    } catch (err) {
      console.error("Failed to accept invite:", err)
      setAccepting(false)

      const message =
        axios.isAxiosError(err) && err.response?.status === 410
          ? "This invite has already been used the maximum number of times."
          : getErrorMessage(err, "Could not join this project. Please try again.")
      setError(message)
      showErrorToast("Couldn't accept invite", message)
    }
  }

  if (loading) {
    return (
      <InviteScreen>
        <p className="text-sm text-brand-muted">Loading invite…</p>
      </InviteScreen>
    )
  }

  if (!user) {
    return (
      <InviteScreen>
        <Card className="w-full max-w-sm">
          <CardHeader>
            <CardTitle className="text-xl">You&apos;re invited</CardTitle>
            <CardDescription>
              Sign in or create an account to join this project.
            </CardDescription>
          </CardHeader>

          <CardContent className="flex flex-col gap-3">
            <Button
              render={<Link to={`/auth/login?next=${invitePath(id ?? "")}`} />}
              className="w-full bg-brand text-brand-accent hover:bg-brand-hover"
            >
              Sign in
            </Button>

            <Button
              variant="outline"
              render={<Link to={`/auth/signup?next=${invitePath(id ?? "")}`} />}
              className="w-full"
            >
              Create an account
            </Button>
          </CardContent>
        </Card>
      </InviteScreen>
    )
  }

  if (error) {
    return (
      <InviteScreen>
        <Card className="w-full max-w-sm">
          <CardHeader>
            <CardTitle className="text-xl">Invite unavailable</CardTitle>
            <CardDescription>{error}</CardDescription>
          </CardHeader>

          <CardFooter>
            <Button
              render={<Link to="/projects" />}
              className="w-full bg-brand text-brand-accent hover:bg-brand-hover"
            >
              Go to my projects
            </Button>
          </CardFooter>
        </Card>
      </InviteScreen>
    )
  }

  if (!invite) {
    return (
      <InviteScreen>
        <p className="text-sm text-brand-muted">Loading invite…</p>
      </InviteScreen>
    )
  }

  const usesLeft = invite.maxUses - invite.currentUses

  return (
    <InviteScreen>
      <Card className="w-full max-w-sm">
        <CardHeader>
          <CardTitle className="text-xl">Join this project</CardTitle>
          <CardDescription>
            You are signed in as {user.email}.
          </CardDescription>
        </CardHeader>

        <CardContent className="flex flex-col gap-4">
          <p className="text-sm text-brand-muted">
            Accepting adds you to the project so you can review its videos.
          </p>

          <p className="text-xs text-brand-muted">
            {usesLeft === 1
              ? "This link can be used one more time."
              : `This link can be used ${usesLeft} more times.`}
          </p>

          <Button
            type="button"
            disabled={accepting}
            onClick={handleAccept}
            className="w-full bg-brand text-brand-accent hover:bg-brand-hover"
          >
            {accepting ? "Joining…" : "Accept invite"}
          </Button>
        </CardContent>

        <CardFooter>
          <p className="text-sm text-muted-foreground">
            Changed your mind?{" "}
            <Link to="/projects" className="text-brand-link hover:underline">
              Go to my projects
            </Link>
          </p>
        </CardFooter>
      </Card>
    </InviteScreen>
  )
}

function InviteScreen({ children }: { children: ReactNode }) {
  return (
    <main className="flex min-h-screen items-center justify-center bg-brand-canvas px-6 py-10">
      {children}
    </main>
  )
}
