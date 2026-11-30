const API_ROOT = (
  import.meta.env.VITE_API_BASE_URL || 'http://localhost:8081/uniworks'
).replace(/\/uniworks\/?$/, '');

async function getJson(path) {
  const response = await fetch(`${API_ROOT}${path}`);

  if (!response.ok) {
    throw new Error(
      `Could not load study options. Server returned ${response.status}.`
    );
  }

  return response.json();
}

export async function getStudyFields() {
  return getJson('/catalogue/study-fields');
}

export async function getCourses(studyFieldId) {
  if (!studyFieldId) {
    return [];
  }

  return getJson(`/catalogue/study-fields/${studyFieldId}/courses`);
}

export async function getResidentialAreas() {
  return getJson('/catalogue/residential-areas');
}