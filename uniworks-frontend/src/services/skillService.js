import api from './api';

export const getSkills = async () => api('/skill', { auth: false });

export async function resolveSkillIds(names) {
  const unique = [
    ...new Map(
      names
        .map((n) => n.trim())
        .filter(Boolean)
        .map((n) => [n.toLowerCase(), n])
    ).values()
  ];

  if (!unique.length) return [];

  let existing = await getSkills();
  const ids = [];

  for (const name of unique) {
    let skill = existing.find(
      (s) => s.skillName.toLowerCase() === name.toLowerCase()
    );

    if (!skill) {
      try {
        skill = await api('/skill/suggest', {
          method: 'POST',
          body: { name }
        });
        existing.push(skill);
      } catch (e) {
        if (e.status !== 409) throw e;

        existing = await getSkills();

        skill = existing.find(
          (s) => s.skillName.toLowerCase() === name.toLowerCase()
        );
      }
    }

    if (!skill) {
      throw new Error(`Could not add the skill "${name}".`);
    }

    ids.push(skill.skillId);
  }

  return ids;
}