import { useEffect, useState } from 'react';
import api from '../api/api';
import JobCard from '../components/JobCard';

export default function SavedJobsPage() {
  const [jobs, setJobs] = useState([]);

  const load = async () => {
    const { data } = await api.get('/student/bookmarks');
    setJobs(data);
  };

  useEffect(() => { load(); }, []);

  const remove = async (jobId) => {
    await api.delete(`/student/bookmarks/${jobId}`);
    load();
  };

  const apply = async (jobId) => {
    await api.post(`/student/jobs/${jobId}/apply`);
  };

  return (
    <section>
      <div className="page-heading"><h2>Saved Jobs</h2><p>Review bookmarked opportunities and apply when ready.</p></div>
      <div className="jobs-grid">
        {jobs.map((job) => <JobCard key={job.id} job={job} onApply={apply} onRemove={remove} />)}
        {!jobs.length && <div className="panel">No saved jobs yet.</div>}
      </div>
    </section>
  );
}
