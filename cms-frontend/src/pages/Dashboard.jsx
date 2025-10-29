import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { createComplaint, listComplaints } from '../api/complaints.js'

export default function Dashboard() {
  const [subject, setSubject] = useState('')
  const [category, setCategory] = useState('General')
  const [priority, setPriority] = useState('HIGH')
  const [description, setDescription] = useState('')
  const [page, setPage] = useState(null)
  const [err, setErr] = useState(null)

  const load = async () => {
    try {
      const data = await listComplaints({ page: 0, size: 10 })
      setPage(data)
    } catch (e) {
      setErr(e?.response?.data?.message || 'Load failed')
    }
  }

  useEffect(() => { load() }, [])

  const submit = async (e) => {
    e.preventDefault()
    setErr(null)
    try {
      await createComplaint({ subject, category, priority, description })
      setSubject(''); setDescription('')
      load()
    } catch (e) {
      setErr(e?.response?.data?.message || 'Create failed')
    }
  }

  return (
    <div className="grid gap-6">
      <div className="card">
        <h2 className="text-lg font-semibold mb-3">Create Complaint</h2>
        <form onSubmit={submit} className="grid gap-3 md:grid-cols-2">
          <input placeholder="Subject" value={subject} onChange={e => setSubject(e.target.value)} />
          <input placeholder="Category" value={category} onChange={e => setCategory(e.target.value)} />
          <select value={priority} onChange={e => setPriority(e.target.value)}>
            <option>LOW</option><option>MEDIUM</option><option>HIGH</option><option>URGENT</option>
          </select>
          <textarea className="md:col-span-2" rows="3" placeholder="Description" value={description} onChange={e => setDescription(e.target.value)} />
          <div className="md:col-span-2"><button type="submit">Submit</button></div>
        </form>
        {err && <p className="text-red-600 text-sm mt-2">{err}</p>}
      </div>

      <div className="card">
        <h2 className="text-lg font-semibold mb-3">My Complaints</h2>
        {!page?.content?.length ? <p>No items.</p> : (
          <ul className="space-y-2">
            {page.content.map(c => (
              <li key={c.id} className="flex justify-between items-center border-b pb-2">
                <div>
                  <Link className="text-blue-600 hover:underline" to={`/complaints/${c.id}`}>{c.subject}</Link>
                  <div className="text-sm text-gray-600">{c.status} • {c.category} • {c.priority}</div>
                </div>
                <div className="text-sm">{c.assignedToId ? 'Assigned' : 'Unassigned'}</div>
              </li>
            ))}
          </ul>
        )}
      </div>
    </div>
  )
}
