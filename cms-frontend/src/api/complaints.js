import http from './http'

export async function createComplaint(payload) {
  const { data } = await http.post('/api/complaints', payload)
  return data
}

export async function listComplaints(params = {}) {
  const { data } = await http.get('/api/complaints', { params })
  return data
}

export async function getComplaint(id) {
  const { data } = await http.get(`/api/complaints/${id}`)
  return data
}

export async function assignComplaint(id, assigneeId) {
  const body = assigneeId ? { assigneeId } : {}
  const { data } = await http.put(`/api/complaints/${id}/assign`, body)
  return data
}

export async function unassignComplaint(id) {
  const { data } = await http.delete(`/api/complaints/${id}/assign`)
  return data
}

export async function updateStatus(id, status, note) {
  const { data } = await http.put(`/api/complaints/${id}/status`, { status, note })
  return data
}

export async function listUnassigned(params = {}) {
  const { data } = await http.get('/api/complaints/queue/unassigned', { params })
  return data
}

export async function listMyQueue(params = {}) {
  const { data } = await http.get('/api/complaints/queue/mine', { params })
  return data
}
