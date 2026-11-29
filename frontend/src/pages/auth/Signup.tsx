import { Button } from "../../components/ui/button"
import { Link, useNavigate, useSearchParams } from "react-router-dom"
import {
  Card,
  CardContent,
  CardDescription,
  CardFooter,
  CardHeader,
  CardTitle,
} from "../../components/ui/card"
import { ToggleGroup, ToggleGroupItem } from "@/components/ui/toggle-group"
import { useState } from "react"
import type { Role } from "@/types/auth"
import { getCurrentUser, login, signup } from "@/api/client"
import { getErrorMessage, showErrorToast } from "@/utils/toast"

const inputClasses =
  "h-9 w-full rounded-lg border border-brand-line bg-white px-3 text-sm text-brand outline-none transition-colors placeholder:text-brand-muted focus-visible:border-brand-link focus-visible:ring-3 focus-visible:ring-brand-accent/40"

const segmentClasses =
  "h-9 flex-1 gap-1.5 border-brand-line bg-white text-sm font-medium text-brand transition-colors hover:bg-brand-canvas  aria-pressed:bg-brand aria-pressed:text-white "

  export default function Signup() {
    const navigate = useNavigate()
  const [role, setRole] = useState<Role>("CUSTOMER")
  const [searchParams] = useSearchParams()

  const next = searchParams.get("next")
  const redirectTo = next?.startsWith("/") && !next.startsWith("//") ? next : "/projects"

  async function handleSignup(e: any) {
    e.preventDefault();

    const form = e.currentTarget;
    const email = (form.elements.namedItem("email") as HTMLInputElement).value;
    const password = (form.elements.namedItem("password") as HTMLInputElement).value;
    const confirmPassword = (form.elements.namedItem("confirmPassword") as HTMLInputElement).value;

    if (password !== confirmPassword) {
      showErrorToast("Account creation failed", "Passwords do not match.")
      return
    }

    try {
      await signup(email, password, role);
      await login(email, password);
      const user = await getCurrentUser();
      localStorage.setItem("user", JSON.stringify(user))
      navigate(redirectTo)
    } catch (e) {
      console.error(e)
      showErrorToast(
        "Account creation failed",
        getErrorMessage(e, "Please check your details and try again.")
      )
    }

  }

  return (
    <Card className="w-full max-w-sm">
      <CardHeader>
        <CardTitle className="text-xl">Create an account</CardTitle>
        <CardDescription>Get started with your editing workspace.</CardDescription>
      </CardHeader>

      <CardContent>
        <form
          className="flex flex-col gap-4"
          onSubmit={handleSignup}
        >
          <div className="flex flex-col gap-1.5">
            <label htmlFor="name" className="text-sm font-medium">
              Name
            </label>
            <input
              id="name"
              name="name"
              type="text"
              autoComplete="name"
              required
              placeholder="Ada Lovelace"
              className={inputClasses}
            />
          </div>

          <div className="flex flex-col gap-1.5">
            <label htmlFor="email" className="text-sm font-medium">
              Email
            </label>
            <input
              id="email"
              name="email"
              type="email"
              autoComplete="email"
              required
              placeholder="you@example.com"
              className={inputClasses}
            />
          </div>

          <div className="flex flex-col gap-1.5">
            <label htmlFor="password" className="text-sm font-medium">
              Password
            </label>
            <input
              id="password"
              name="password"
              type="password"
              autoComplete="new-password"
              required
              minLength={8}
              placeholder="At least 8 characters"
              className={inputClasses}
            />
          </div>

          <div className="flex flex-col gap-1.5">
            <label htmlFor="confirmPassword" className="text-sm font-medium">
              Confirm password
            </label>
            <input
              id="confirmPassword"
              name="confirmPassword"
              type="password"
              autoComplete="new-password"
              required
              minLength={8}
              placeholder="Repeat your password"
              className={inputClasses}
            />
          </div>
          <div className="flex flex-col gap-1.5">
            <span id="signup-role-label" className="text-sm font-medium">
              Account type
            </span>
            <ToggleGroup
              aria-labelledby="signup-role-label"
              variant="outline"
              spacing={0}
              value={[role]}
              onValueChange={(value) => {
                const next = value[0]
                if (next) setRole(next as Role)
              }}
              className="w-full"
            >
              <ToggleGroupItem value="CUSTOMER" className={segmentClasses}>
                Customer
              </ToggleGroupItem>
              <ToggleGroupItem value="EDITOR" className={segmentClasses}>
                Editor
              </ToggleGroupItem>
            </ToggleGroup>
            <p className="text-xs text-brand-muted">
              Customers submit videos for editing. Editors review and work on
              them.
            </p>
          </div>

          <label className="flex items-start gap-2 text-sm text-muted-foreground">
            <input
              type="checkbox"
              name="terms"
              required
              className="mt-0.5 size-4 rounded border-input accent-primary"
            />
            I agree to the terms of service and privacy policy.
          </label>

          <Button type="submit"  size="lg" className="mt-2 w-full">
            Create account
          </Button>
        </form>
      </CardContent>

      <CardFooter>
        <p className="text-sm text-muted-foreground">
          Already have an account?{" "}
          <Link
            to="/auth/login"
            className="text-brand-link hover:underline"
          >
            Sign in
          </Link>
        </p>
      </CardFooter>
    </Card>
  )
}
