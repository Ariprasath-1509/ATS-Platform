import { useAuth } from 'react-oidc-context'
import { useQuery } from '@tanstack/react-query'
import { getMe } from './client'

export function useMe() {
  const auth = useAuth()
  const token = auth.user?.access_token ?? ''

  return useQuery({
    queryKey: ['me'],
    queryFn: () => getMe(token),
    enabled: !!token,
  })
}
