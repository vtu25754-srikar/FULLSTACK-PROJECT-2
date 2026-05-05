import { useEffect, useState } from 'react';
import api from '../api/api';
import JobCard from '../components/JobCard';
import StatCard from '../components/StatCard';

export default function StudentDashboard() {
  const [dashboard, setDashboard] = useState({});
  const [profile, setProfile] = useState({ skills: '' });
  const [applications, setApplications] = useState([]);
  const [recommendations, setRecommendations] = useState([]);
  const [message, setMessage] = useState('');

  const load = async () => {
    const [dash, prof, apps, recs] = await Promise.all([
      api.get('/student/dashboard'),
      api.get('/student/profile'),
      api.get('/student/applications'),
      api.get('/student/recommendations'),
    ]);
    setDashboard(dash.data);
    setProfile(prof.data);
    setApplications(apps.data);
    setRecommendations(recs.data);
  };

  useEffect(() => { load(); }, []);

  const saveProfile = async (event) => {
    event.preventDefault();
    await api.put('/student/profile', { skills: profile.skills });
    setMessage('Profile updated');
    load();
  };

  const uploadResume = async (event) => {
    const file = event.target.files?.[0];
    if (!file) return;
    const formData = new FormData();
    formData.append('file', file);
    await api.post('/student/profile/resume', formData);
    setMessage('Resume uploaded');
    load();
  };

  const apply = async (jobId) => {
    await api.post(`/student/jobs/${jobId}/apply`);
    setMessage('Application submitted');
    load();
  };

  return (
    <section>
      <div className="page-heading"><h2>Student Dashboard</h2><p>Applications, saved roles, and recommendations in one place.</p></div>
      <div className="stats-grid">
        <StatCard label="Applications" value={dashboard.totalApplications} />
        <StatCard label="Shortlisted" value={dashboard.shortlistedJobs} />
        <StatCard label="Saved Jobs" value={dashboard.savedJobs} />
        <StatCard label="Recommended" value={dashboard.recommendedJobs} />
      </div>

      <div className="two-column">
        <form className="panel" onSubmit={saveProfile}>
          <h3>Profile</h3>
          <textarea rows="5" placeholder="Skills, separated by commas" value={profile.skills || ''} onChange={(e) => setProfile({ ...profile, skills: e.target.value })} />
          <input type="file" accept=".pdf,.doc,.docx" onChange={uploadResume} />
          {profile.resumeFileName && <span className="muted">Resume: {profile.resumeFileName}</span>}
          {message && <span className="success">{message}</span>}
          <button>Save profile</button>
        </form>

        <div className="panel">
          <h3>Application Status</h3>
          <div className="list">
            {applications.map((item) => (
              <div className="list-row" key={item.id}>
                <span>{item.job.title}</span>
                <strong>{item.status}</strong>
              </div>
            ))}
            {!applications.length && <span className="muted">No applications yet.</span>}
          </div>
        </div>
      </div>

      <h3 className="section-title">Recommended Jobs</h3>
      <div className="jobs-grid">
        {recommendations.map((job) => <JobCard key={job.id} job={job} onApply={apply} />)}
      </div>
    </section>
  );
}
