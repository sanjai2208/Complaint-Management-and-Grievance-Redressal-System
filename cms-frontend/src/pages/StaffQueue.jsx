import { useEffect, useState } from 'react'
import { listUnassigned, listMyQueue, assignComplaint, unassignComplaint } from '../api/complaints.js'

export default function StaffQueue() {
  const [tab, setTab] = useState('unassigned')
  const [page, setPage] = useState(null)
  const [err, setErr] = useState(null)

  const load = async () => {
    try {
      const data = tab === 'unassigned'
        ? await listUnassigned({ status: 'OPEN', page: 0, size: 10 })
        : await listMyQueue({ page: 0, size: 10 })
      setPage(data)
    } catch (e) {
      setErr(e?.response?.data?.message || 'Load failed')
    }
  }

  useEffect(() => { load() }, [tab])

  const selfAssign = async (id) => { await assignComplaint(id); load() }
  const selfUnassign = async (id) => { await unassignComplaint(id); load() }

  return (
    <div className="grid gap-6">
      <div className="flex gap-2">
        <button onClick={() => setTab('unassigned')} className={tab==='unassigned'?'bg-blue-700':'bg-blue-600'}>Unassigned</button>
        <button onClick={() => setTab('mine')} className={tab==='mine'?'bg-blue-700':'bg-blue-600'}>My Queue</button>
      </div>
      {err && <p className="text-red-600 text-sm">{err}</p>}
      <div className="card">
        {!page?.content?.length ? <p>No items.</p> : (
          <ul className="space-y-2">
            {page.content.map(c => (
              <li key={c.id} className="flex justify-between items-center border-b pb-2">
                <div>
                  <div className="font-medium">{c.subject}</div>
                  <div className="text-sm text-gray-600">{c.status} • {c.category} • {c.priority}</div>
                </div>
                <div className="space-x-2">
                  {tab === 'unassigned'
                    ? <button onClick={() => selfAssign(c.id)}>Self-assign</button>
                    : <button className="bg-gray-600 hover:bg-gray-700" onClick={() => selfUnassign(c.id)}>Unassign</button>}
                </div>
              </li>
            ))}
          </ul>
        )}
      </div>
    </div>
  )
}
