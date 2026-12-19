import ProjectForm from '../components/ProjectForm.jsx';
import { manager } from '../services/api.js';

export default function AddProject() {
  return (
    <>
      <h1>Add project</h1>
      <ProjectForm submitLabel="Create project" onSubmit={manager.createProject} />
    </>
  );
}
