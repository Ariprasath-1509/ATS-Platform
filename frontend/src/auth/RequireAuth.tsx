import { useEffect, type ReactNode } from 'react'
import { useAuth } from 'react-oidc-context'

export function RequireAuth({ children }: { children: ReactNode }) {
  const auth = useAuth()

  useEffect(() => {
    if (!auth.isLoading && !auth.isAuthenticated && !auth.activeNavigator) {
      auth.signinRedirect()
    }
  }, [auth])

  if (auth.error) {
    return (
      <div className="flex h-screen items-center justify-center text-red-600">
        Authentication error: {auth.error.message}
      </div>
    )
  }

  if (!auth.isAuthenticated) {
    return (
      <div className="flex h-screen items-center justify-center text-slate-500">
        Redirecting to login…
      </div>
    )
  }

  return <>{children}</>
}
