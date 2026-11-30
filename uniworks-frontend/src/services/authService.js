import api, { setToken } from './api';

/** Turns the backend's { token, user, student | client } into the flat user object the UI uses. */
export const normalizeAuth = ({ user, student, client }) => {
  const profile = student || client || {};
  return {
    id: user.id,
    role: user.role,
    fullName: user.fullName,
    name: user.fullName,
    email: user.email,
    phone: user.phone,
    avatar: profile.profileImage || null,
    bio: profile.bio || '',
    location: profile.location || '',
    course: student?.course,
    institution: student?.institution,
    company: client?.companyName,
  };
};

export async function loginRequest(email, password) {
  const data = await api('/auth/login', { method: 'POST', body: { email, password }, auth: false });
  setToken(data.token);
  return normalizeAuth(data);
}

export async function registerRequest(payload) {
  const data = await api('/auth/register', { method: 'POST', body: payload, auth: false });
  setToken(data.token);
  return normalizeAuth(data);
}

export async function fetchMe() {
  return normalizeAuth(await api('/auth/me'));
}

export async function deleteAccountRequest() {
  return api('/auth/account', { method: 'DELETE' });
}
