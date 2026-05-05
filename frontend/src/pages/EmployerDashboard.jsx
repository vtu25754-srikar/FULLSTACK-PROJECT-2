import { useEffect, useState } from 'react';
import api from '../api/api';
import StatCard from '../components/StatCard';

const emptyJob = { title: '', description: '', skills: '', salary: '', location: '', experience: '', jobType: 'Full Time' };

export default function EmployerDashboard() {
  const [dashboard, setDashboard] = useState({});
  const [jobs, setJobs] = useState([]);
  const [form, setForm] = useState(emptyJob);
  const [editingId, setEditingId] = useState(null);
  const [applicants, setApplicants] = useState([]);

  const load = async () => {
    const [dash, myJobs] = await Promise.all([api.get('/employer/dashboard'), api.get('/employer/jobs')]);
    setDashboard(dash.data);
    setJobs(myJobs.data);
  };

  useEffect(() => { load(); }, []);

  const submit = async (event) => {
    event.preventDefault();
    const payload = { ...form, salary: form.salary ? Number(form.salary) : null };
    if (editingId) {
      await api.put(`/employer/jobs/${editingId}`, payload);
    } else {
      await api.post('/employer/jobs', payload);
    }
    setForm(emptyJob);
    setEditingId(null);
    load();
  };

  const edit = (job) => {
    setEditingId(job.id);
    setForm({ title: job.title, description: job.description, skills: job.skills || '', salary: job.salary || '', location: job.location || '', experience: job.experience || '', jobType: job.jobType || 'Full Time' });
  };

  const remove = async (id) => {
    await api.delete(`/employer/jobs/${id}`);
    load();
  };

  const viewApplicants = async (jobId) => {
    const { data } = await api.get(`/employer/jobs/${jobId}/applicants`);
    setApplicants(data);
  };

  const updateStatus = async (applicationId, status) => {
    await api.patch(`/employer/applications/${applicationId}/status`, null, { params: { status } });
    const activeJob = applicants[0]?.job?.id;
    if (activeJob) viewApplicants(activeJob);
    load();
  };

  return (
    <section>
      <div className="page-heading"><h2>Employer Dashboard</h2><p>Post jobs, manage listings, and review candidates.</p></div>
      <div className="stats-grid">
        <StatCard label="Jobs Posted" value={dashboard.jobsPosted} />
        <StatCard label="Applications Received" value={dashboard.applicationsReceived} />
      </div>

      <div className="two-column">
        <form className="panel" onSubmit={submit}>
          <h3>{editingId ? 'Edit Job' : 'Post Job'}</h3>
          <input placeholder="Title" value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} required />
          <textarea rows="4" placeholder="Description" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} required />
          <input placeholder="Skills" value={form.skills} onChange={(e) => setForm({ ...form, skills: e.target.value })} />
          <input type="number" placeholder="Salary" value={form.salary} onChange={(e) => setForm({ ...form, salary: e.target.value })} />
          <input placeholder="Location" value={form.location} onChange={(e) => setForm({ ...form, location: e.target.value })} />
          <input placeholder="Experience" value={form.experience} onChange={(e) => setForm({ ...form, experience: e.target.value })} />
          <select value={form.jobType} onChange={(e) => setForm({ ...form, jobType: e.target.value })}>
            <option>Full Time</option>
            <option>Part Time</option>
            <option>Internship</option>
            <option>Remote</option>
          </select>
          <button>{editingId ? 'Update job' : 'Publish job'}</button>
        </form>

        <div className="panel">
          <h3>Applicants</h3>
          <div className="list">
            {applicants.map((item) => (
              <div className="list-row" key={item.id}>
                <span>{item.student.name} - {item.job.title}</span>
                <div className="inline-actions">
                  <button onClick={() => updateStatus(item.id, 'SHORTLISTED')}>Shortlist</button>
                  <button className="danger" onClick={() => updateStatus(item.id, 'REJECTED')}>Reject</button>
                </div>
              </div>
            ))}
            {!applicants.length && <span className="muted">Select a job to view applicants.</span>}
          </div>
        </div>
      </div>

      <h3 className="section-title">Posted Jobs</h3>
      <div className="table-panel">
        {jobs.map((job) => (
          <div className="job-row" key={job.id}>
            <div><strong>{job.title}</strong><span>{job.location || 'Remote'} - {job.salary || 'Negotiable'}</span></div>
            <div className="inline-actions">
              <button onClick={() => viewApplicants(job.id)}>Applicants</button>
              <button onClick={() => edit(job)}>Edit</button>
              <button className="danger" onClick={() => remove(job.id)}>Delete</button>
            </div>
          </div>
        ))}
      </div>
    </section>
  );
}
