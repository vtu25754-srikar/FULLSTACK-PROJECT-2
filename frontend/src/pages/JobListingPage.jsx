import { useEffect, useState } from 'react';
import api from '../api/api';
import JobCard from '../components/JobCard';
import { useAuth } from '../context/AuthContext';

export default function JobListingPage() {
  const { user } = useAuth();
  const [jobs, setJobs] = useState([]);
  const [filters, setFilters] = useState({ keyword: '', location: '', minSalary: '', maxSalary: '', experience: '', jobType: '', sortBy: 'latest' });
  const [message, setMessage] = useState('');

  const load = async () => {
    const params = Object.fromEntries(Object.entries(filters).filter(([, value]) => value !== ''));
    const { data } = await api.get('/jobs', { params });
    setJobs(data);
  };

  useEffect(() => { load(); }, []);

  const apply = async (jobId) => {
    await api.post(`/student/jobs/${jobId}/apply`);
    setMessage('Application submitted');
  };

  const save = async (jobId) => {
    await api.post(`/student/bookmarks/${jobId}`);
    setMessage('Job saved');
  };

  return (
    <section>
      <div className="page-heading"><h2>Job Listings</h2><p>Search open roles with salary, location, experience, and type filters.</p></div>
      <form className="filter-bar" onSubmit={(event) => { event.preventDefault(); load(); }}>
        <input placeholder="Keyword" value={filters.keyword} onChange={(e) => setFilters({ ...filters, keyword: e.target.value })} />
        <input placeholder="Location" value={filters.location} onChange={(e) => setFilters({ ...filters, location: e.target.value })} />
        <input type="number" placeholder="Min salary" value={filters.minSalary} onChange={(e) => setFilters({ ...filters, minSalary: e.target.value })} />
        <input type="number" placeholder="Max salary" value={filters.maxSalary} onChange={(e) => setFilters({ ...filters, maxSalary: e.target.value })} />
        <input placeholder="Experience" value={filters.experience} onChange={(e) => setFilters({ ...filters, experience: e.target.value })} />
        <select value={filters.jobType} onChange={(e) => setFilters({ ...filters, jobType: e.target.value })}>
          <option value="">All types</option>
          <option value="Full Time">Full Time</option>
          <option value="Part Time">Part Time</option>
          <option value="Internship">Internship</option>
          <option value="Remote">Remote</option>
        </select>
        <select value={filters.sortBy} onChange={(e) => setFilters({ ...filters, sortBy: e.target.value })}>
          <option value="latest">Latest</option>
          <option value="salary">Highest salary</option>
        </select>
        <button>Search</button>
      </form>
      {message && <p className="success">{message}</p>}
      <div className="jobs-grid">
        {jobs.map((job) => (
          <JobCard
            key={job.id}
            job={job}
            action={user?.role === 'STUDENT' ? 'student' : 'view'}
            onApply={user?.role === 'STUDENT' ? apply : undefined}
            onSave={user?.role === 'STUDENT' ? save : undefined}
          />
        ))}
        {!jobs.length && <div className="panel">No jobs match your filters.</div>}
      </div>
    </section>
  );
}
