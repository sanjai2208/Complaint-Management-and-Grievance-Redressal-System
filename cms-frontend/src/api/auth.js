import http from './http'

export async function register(email, fullName, password) {
  const { data } = await http.post('/api/auth/register', { email, fullName, password })
  return data
}

export async function login(email, password) {
  const { data } = await http.post('/api/auth/login', { email, password })
  return data
}

export async function me() {
  const { data } = await http.get('/api/users/me')
  return data
}
