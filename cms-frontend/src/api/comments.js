import http from './http'

export async function addComment(complaintId, content) {
  const { data } = await http.post(`/api/complaints/${complaintId}/comments`, { content })
  return data
}

export async function listComments(complaintId, page = 0, size = 20) {
  const { data } = await http.get(`/api/complaints/${complaintId}/comments`, { params: { page, size } })
  return data
}
