import { useState, type FormEvent } from 'react'
import { Dialog, DialogClose, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle, DialogTrigger } from '@/components/ui/dialog'
import { UserPlus } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { Field, FieldGroup } from '@/components/ui/field'
import { Label } from '@/components/ui/label'
import { Input } from '@/components/ui/input'
import { createInvite } from '@/api/invite'
import { getErrorMessage, showErrorToast } from '@/utils/toast'

type InviteDialogProps = {
  projectId: string
}

export default function InviteDialog({ projectId }: InviteDialogProps) {
  const [inviteOpen, setInviteOpen] = useState(false)
  const [inviteLink, setInviteLink] = useState<string | null>(null)
  const [creatingInvite, setCreatingInvite] = useState(false)
  const [inviteCopied, setInviteCopied] = useState(false)

  async function handleInviteCreate(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()

    const form = event.currentTarget
    const maxUses = Number(
      (form.elements.namedItem("maxuses") as HTMLInputElement).value
    )

    try {
      setCreatingInvite(true)
      const inviteId = await createInvite(projectId, maxUses)
      setInviteCopied(false)
      setInviteLink(`${window.location.origin}/invite/${inviteId}`)
    } catch (err) {
      console.error("Failed to create invite:", err)
      showErrorToast(
        "Couldn't create invite",
        getErrorMessage(err, "Please check the allowed uses and try again.")
      )
    } finally {
      setCreatingInvite(false)
    }
  }

  function handleInviteOpenChange(open: boolean) {
    setInviteOpen(open)
    
    if (!open) {
      setInviteLink(null)
      setInviteCopied(false)
    }
  }

  async function handleInviteCopy() {
    if (!inviteLink) return

    try {
      await navigator.clipboard.writeText(inviteLink)
      setInviteCopied(true)
    } catch (err) {
      console.error("Failed to copy invite link:", err)
      showErrorToast("Couldn't copy invite link", "Copy the link manually instead.")
    }
  }

  return (
    <Dialog open={inviteOpen} onOpenChange={handleInviteOpenChange}>
      <DialogTrigger
        render={
          <Button
            variant="outline"
            className="h-9 gap-2 border-brand-line bg-white px-3 text-sm font-medium text-brand hover:bg-brand-canvas"
          />
        }
      >
        <UserPlus className="size-4" />
        Invite collaborators
      </DialogTrigger>

      <DialogContent className="sm:max-w-sm">
        {inviteLink ? (
          <>
            <DialogHeader>
              <DialogTitle className="text-xl font-bold text-brand">
                Invite link created
              </DialogTitle>

              <DialogDescription className="text-brand-muted">
                Share this link with a collaborator. It stops working once
                it has been used the number of times you chose.
              </DialogDescription>
            </DialogHeader>

            <FieldGroup>
              <Field>
                <Label htmlFor="invitelink">Invite link</Label>

                <Input
                  id="invitelink"
                  readOnly
                  value={inviteLink}
                  onFocus={(event) => event.target.select()}
                />
              </Field>
            </FieldGroup>

            <DialogFooter>
              <DialogClose render={<Button variant="outline" />}>
                Done
              </DialogClose>

              <Button
                type="button"
                onClick={handleInviteCopy}
                className="bg-brand text-brand-accent hover:bg-brand-hover"
              >
                {inviteCopied ? "Copied!" : "Copy link"}
              </Button>
            </DialogFooter>
          </>
        ) : (
          <form onSubmit={handleInviteCreate} className="grid gap-4">
            <DialogHeader>
              <DialogTitle className="text-xl font-bold text-brand">
                Invite collaborators
              </DialogTitle>

              <DialogDescription className="text-brand-muted">
                Create a link that lets a collaborator join this project.
              </DialogDescription>
            </DialogHeader>

            <FieldGroup>
              <Field>
                <Label htmlFor="maxuses">Allowed uses</Label>

                <Input
                  id="maxuses"
                  name="maxuses"
                  type="number"
                  min={1}
                  defaultValue={1}
                  autoComplete="off"
                />
              </Field>
            </FieldGroup>

            <DialogFooter>
              <DialogClose render={<Button variant="outline" />}>
                Cancel
              </DialogClose>

              <Button
                type="submit"
                disabled={creatingInvite}
                className="bg-brand text-brand-accent hover:bg-brand-hover"
              >
                {creatingInvite ? "Creating…" : "Create link"}
              </Button>
            </DialogFooter>
          </form>
        )}
      </DialogContent>
    </Dialog>
  )
}
