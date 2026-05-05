import { Bookmark, CheckCircle2, MapPin, IndianRupee } from 'lucide-react';

export default function JobCard({ job, onApply, onSave, onRemove, action = 'student' }) {
  return (
    <article className="job-card">
      <div>
        <div className="job-card__top">
          <h3>{job.title}</h3>
          <span>{job.jobType || 'Full Time'}</span>
        </div>
        <p>{job.description}</p>
      </div>
      <div className="job-meta">
        <span><MapPin size={16} />{job.location || 'Remote'}</span>
        <span><IndianRupee size={16} />{job.salary || 'Negotiable'}</span>
        <span>{job.experience || 'Any experience'}</span>
      </div>
      <div className="skills">{job.skills?.split(',').filter(Boolean).map((skill) => <span key={skill}>{skill.trim()}</span>)}</div>
      <div className="card-actions">
        {action === 'student' && <button onClick={() => onApply?.(job.id)}><CheckCircle2 size={18} />Apply</button>}
        {onSave && <button className="secondary" onClick={() => onSave(job.id)}><Bookmark size={18} />Save</button>}
        {onRemove && <button className="secondary" onClick={() => onRemove(job.id)}>Remove</button>}
      </div>
    </article>
  );
}
