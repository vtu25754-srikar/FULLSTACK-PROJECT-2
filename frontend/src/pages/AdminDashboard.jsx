import { useEffect, useState } from 'react';
import api from '../api/api';
import StatCard from '../components/StatCard';

export default function AdminDashboard() {
  const [dashboard, setDashboard] = useState({});
  const [users, setUsers] = useState([]);
  const [jobs, setJobs] = useState([]);

  useEffect(() => {
    Promise.all([api.get('/admin/dashboard'), api.get('/admin/users'), api.get('/admin/jobs')]).then(([dash, allUsers, allJobs]) => {
      setDashboard(dash.data);
      setUsers(allUsers.data);
      setJobs(allJobs.data);
    });
  }, []);

  return (
    <section>
      <div className="page-heading"><h2>Admin Dashboard</h2><p>System-wide users, jobs, and application analytics.</p></div>
      <div className="stats-grid">
        <StatCard label="Total Users" value={dashboard.totalUsers} />
        <StatCard label="Total Jobs" value={dashboard.totalJobs} />
        <StatCard label="Applications" value={dashboard.totalApplications} />
      </div>

      <div className="two-column">
        <div className="panel">
          <h3>Users</h3>
          <div className="list">
            {users.map((user) => <div className="list-row" key={user.id}><span>{user.name}</span><strong>{user.role}</strong></div>)}
          </div>
        </div>
        <div className="panel">
          <h3>Jobs</h3>
          <div className="list">
            {jobs.map((job) => <div className="list-row" key={job.id}><span>{job.title}</span><strong>{job.location || 'Remote'}</strong></div>)}
          </div>
        </div>
      </div>
    </section>
  );
}
