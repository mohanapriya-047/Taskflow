import { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import ProjectForm from '../components/ProjectForm.jsx';
import { statusLabel } from '../components/StatusBadge.jsx';
import { Alert, Spinner } from '../components/ui.jsx';
import { errorMessage, manager } from '../services/api.js';

export default function EditProject() {
  const { id } = useParams();
  const [project, setProject] = useState(null);
  const [message, setMessage] = useState('');

  useEffect(() => {
    manager.project(id).then(setProject).catch((e) => setMessage(errorMessage(e)));
  }, [id]);

  if (message) return <Alert>{message}</Alert>;
  if (!project) return <Spinner />;

  return (
    <>
      <h1>Edit project #{project.id}</h1>
      <ProjectForm
        submitLabel="Save changes"
        initial={{
          projectName: project.projectName, description: project.description,
          assignedEmployeeId: String(project.assignedEmployeeId),
          startDate: project.startDate, deadline: project.deadline, priority: project.priority,
          statusLabel: statusLabel(project.status),
        }}
        onSubmit={(body) => manager.updateProject(id, body)}
      />
    </>
  );
}
