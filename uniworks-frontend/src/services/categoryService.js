import api from './api';

export const normalizeCategory = (c) => ({ id: c.categoryId, name: c.categoryName, description: c.description });

export const getCategories = async () => (await api('/category', { auth: false })).map(normalizeCategory);
