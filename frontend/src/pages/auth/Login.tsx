import { Button } from "../../components/ui/button"
import { Link, useNavigate, useSearchParams } from "react-router-dom"
import axios from "axios"
import {
  Card,
  CardContent,
  CardDescription,
  CardFooter,
  CardHeader,
  CardTitle,
} from "../../components/ui/card"
import { login, getCurrentUser } from "../../api/client";
import { getErrorMessage, showErrorToast } from "@/utils/toast"

const inputClasses =
  "h-9 w-full rounded-lg border border-brand-line bg-white px-3 text-sm text-brand outline-none transition-colors placeholder:text-brand-muted focus-visible:border-brand-link focus-visible:ring-3 focus-visible:ring-brand-accent/40"

  export default function Login() {
    const navigate = useNavigate();
    const [searchParams] = useSearchParams();

    const next = searchParams.get("next")
    const redirectTo = next?.startsWith("/") && !next.startsWith("//") ? next : "/projects"

    async function handleLogin(e: any) {
      e.preventDefault();
      const form = e.currentTarget;
      const email = (form.elements.namedItem("email") as HTMLInputElement).value;
      const password = (form.elements.namedItem("password") as HTMLInputElement).value;

      try {
        await login(email, password); 
        const user = await getCurrentUser(); 
        localStorage.setItem("user", JSON.stringify(user)); 
        navigate(redirectTo);
      } catch (error) {
        console.error("Login failed:", error);
        const description =
          axios.isAxiosError(error) && error.response?.status === 401
            ? "Incorrect email or password."
            : getErrorMessage(error, "Please try again.")
        showErrorToast("Sign in failed", description)
      }
    }

  return (
    <Card className="w-full max-w-sm">
      <CardHeader>
        <CardTitle className="text-xl">Welcome back</CardTitle>
        <CardDescription>Sign in to your account to continue.</CardDescription>
      </CardHeader>

      <CardContent>
        <form
          className="flex flex-col gap-4"
          onSubmit={handleLogin}
        >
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
              autoComplete="current-password"
              required
              placeholder="••••••••"
              className={inputClasses}
            />
          </div>

          <div className="flex items-center justify-between">
            <label className="flex items-center gap-2 text-sm text-muted-foreground">
              <input
                type="checkbox"
                name="remember"
                className="size-4 rounded border-input accent-primary"
              />
              Remember me
            </label>
            <Link
              to="/auth/forgot-password"
              className="text-brand-link hover:underline"
            >
              Forgot password?
            </Link>
          </div>

          <Button type="submit" className="mt-2 w-full bg-brand text-brand-accent hover:bg-brand-hover">
            Sign in
          </Button>
        </form>
      </CardContent>

      <CardFooter>
        <p className="text-sm text-muted-foreground">
          Don&apos;t have an account?{" "}
          <Link
            to="/auth/signup"
            className="text-brand-link hover:underline"
          >
            Sign up
          </Link>
        </p>
      </CardFooter>
    </Card>
  )
}
