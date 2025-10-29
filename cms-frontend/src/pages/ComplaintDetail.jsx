import { useEffect, useState, useRef } from 'react'
import { useParams } from 'react-router-dom'
import { getComplaint, updateStatus, assignComplaint, unassignComplaint } from '../api/complaints.js'
import { listComments, addComment } from '../api/comments.js'
import { uploadAttachment, listAttachments, getAttachmentBlobUrl, downloadAttachment } from '../api/attachments.js'
import { useAuth } from '../context/AuthContext.jsx'

export default function ComplaintDetail() {
  const { id } = useParams()
  const { roles } = useAuth()
  const [c, setC] = useState(null)
  const [comment, setComment] = useState('')
  const [comments, setComments] = useState([])
  const [file, setFile] = useState(null)
  const [attachments, setAttachments] = useState([])
  const [imageUrls, setImageUrls] = useState({}) // {attId: objectUrl}
  const [err, setErr] = useState(null)
  const createdUrlsRef = useRef([])

  const load = async () => {
    if (!id) return
    try {
      const data = await getComplaint(id)
      setC(data)
      const cm = await listComments(id, 0, 50)
      setComments(cm.content)
      const ats = await listAttachments(id)
      setAttachments(ats)
      // prefetch image blobs for image/* types
      const imgs = ats.filter(a => a.contentType && a.contentType.startsWith('image/'))
      const map = {}
      for (const a of imgs) {
        const url = await getAttachmentBlobUrl(a.id)
        map[a.id] = url
        createdUrlsRef.current.push(url)
      }
      setImageUrls(map)
    } catch (e) {
      setErr(e?.response?.data?.message || e?.message || 'Load failed')
    }
  }

  useEffect(() => { load() }, [id])

  useEffect(() => {
    return () => { // cleanup object URLs
      createdUrlsRef.current.forEach(url => URL.revokeObjectURL(url))
      createdUrlsRef.current = []
    }
  }, [])

  const postComment = async () => {
    if (!comment) return
    try {
      await addComment(id, comment)
      setComment('')
      load()
    } catch (e) {
      setErr(e?.response?.data?.message || 'Comment failed')
    }
  }

  const doUpload = async () => {
    if (!file) return
    try {
      await uploadAttachment(id, file)
      setFile(null)
      await load()
      alert('Uploaded')
    } catch (e) {
      setErr(e?.response?.data?.message || 'Upload failed')
    }
  }

  const toInProgress = async () => {
    try {
      await updateStatus(id, 'IN_PROGRESS', 'Starting work')
      load()
    } catch (e) {
      setErr(e?.response?.data?.message || 'Status update failed')
    }
  }

  const selfAssign = async () => {
    try {
      await assignComplaint(id)
      load()
    } catch (e) {
      setErr(e?.response?.data?.message || 'Assign failed')
    }
  }

  const selfUnassign = async () => {
    try {
      await unassignComplaint(id)
      load()
    } catch (e) {
      setErr(e?.response?.data?.message || 'Unassign failed')
    }
  }

  return (
    <div className="grid gap-6">
      {err && <p className="text-red-600 text-sm">{err}</p>}
      {!c ? <p>Loading...</p> : (
        <>
          <div className="card">
            <h2 className="text-lg font-semibold">{c.subject}</h2>
            <div className="text-sm text-gray-600">Status: {c.status} • {c.category} • {c.priority}</div>
            <p className="mt-3 whitespace-pre-wrap">{c.description}</p>
            {(roles.includes('STAFF') || roles.includes('ADMIN')) && (
              <div className="mt-4 space-x-2">
                <button onClick={selfAssign}>Self-assign</button>
                <button className="bg-gray-600 hover:bg-gray-700" onClick={selfUnassign}>Unassign</button>
                <button className="bg-green-600 hover:bg-green-700" onClick={toInProgress}>Mark IN_PROGRESS</button>
              </div>
            )}
          </div>

          <div className="card">
            <h3 className="font-semibold mb-2">Attachments</h3>
            {attachments.length === 0 ? <p>No attachments.</p> : (
              <ul className="grid grid-cols-1 md:grid-cols-3 gap-4">
                {attachments.map(a => (
                  <li key={a.id} className="border rounded p-2">
                    {a.contentType?.startsWith('image/') && imageUrls[a.id] ? (
                      <img src={imageUrls[a.id]} alt={a.originalFilename} className="w-full h-40 object-cover rounded" />
                    ) : (
                      <div className="text-sm break-all">{a.originalFilename}</div>
                    )}
                    <div className="flex justify-between items-center mt-2">
                      <span className="text-xs text-gray-600">{(a.size/1024).toFixed(1)} KB</span>
                      <button className="bg-gray-600 hover:bg-gray-700" onClick={() => downloadAttachment(a.id)}>Download</button>
                    </div>
                  </li>
                ))}
              </ul>
            )}
            <div className="flex gap-2 mt-3 items-center">
              <input type="file" onChange={e => setFile(e.target.files?.[0] || null)} className="w-auto" />
              <button onClick={doUpload} disabled={!file}>Upload</button>
            </div>
          </div>

          <div className="card">
            <h3 className="font-semibold mb-2">Comments</h3>
            <ul className="space-y-2 mb-3">
              {comments.map(cm => (
                <li key={cm.id} className="border-b pb-2">
                  <div className="text-sm text-gray-600">{cm.authorEmail} • {new Date(cm.createdAt).toLocaleString()}</div>
                  <div>{cm.content}</div>
                </li>
              ))}
            </ul>
            <div className="flex gap-2">
              <input placeholder="Write a comment" value={comment} onChange={e => setComment(e.target.value)} />
              <button onClick={postComment}>Add</button>
            </div>
          </div>
        </>
      )}
    </div>
  )
}
