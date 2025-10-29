import http, { BASE_URL } from './http'

export async function uploadAttachment(complaintId, file) {
  const form = new FormData()
  form.append('file', file)
  const { data } = await http.post(`/api/complaints/${complaintId}/attachments`, form, {
    headers: { 'Content-Type': 'multipart/form-data' },
  })
  return data
}

export async function listAttachments(complaintId) {
  const { data } = await http.get(`/api/complaints/${complaintId}/attachments`)
  return data
}

export async function getAttachmentBlobUrl(attachmentId) {
  const token = localStorage.getItem('token')
  const resp = await fetch(`${BASE_URL}/api/attachments/${attachmentId}/download`, {
    headers: token ? { Authorization: `Bearer ${token}` } : {},
  })
  if (!resp.ok) {
    const text = await resp.text().catch(() => '')
    throw new Error(`Download failed: ${resp.status} ${text}`)
  }
  const blob = await resp.blob()
  return URL.createObjectURL(blob)
}

export async function downloadAttachment(attachmentId) {
  const token = localStorage.getItem('token')
  const resp = await fetch(`${BASE_URL}/api/attachments/${attachmentId}/download`, {
    headers: token ? { Authorization: `Bearer ${token}` } : {},
  })
  if (!resp.ok) {
    const text = await resp.text().catch(() => '')
    throw new Error(`Download failed: ${resp.status} ${text}`)
  }
  const blob = await resp.blob()
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = '' // let browser use the filename from Content-Disposition
  document.body.appendChild(a)
  a.click()
  a.remove()
  URL.revokeObjectURL(url)
}
