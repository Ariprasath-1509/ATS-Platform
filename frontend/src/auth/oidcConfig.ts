import type { AuthProviderProps } from 'react-oidc-context'

export const oidcConfig: AuthProviderProps = {
  authority: import.meta.env.VITE_KEYCLOAK_AUTHORITY ?? 'http://localhost:8080/realms/meridian',
  client_id: import.meta.env.VITE_KEYCLOAK_CLIENT_ID ?? 'meridian-frontend',
  redirect_uri: import.meta.env.VITE_REDIRECT_URI ?? 'http://localhost:3000',
  post_logout_redirect_uri: import.meta.env.VITE_POST_LOGOUT_REDIRECT_URI ?? 'http://localhost:3000',
  onSigninCallback: () => {
    // Strips the ?code=&state= query params the Authorization Code
    // callback leaves behind so a page refresh doesn't try to redeem them again.
    window.history.replaceState({}, document.title, window.location.pathname)
  },
}
