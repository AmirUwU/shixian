import { http } from './http'

export const authApi = {
  login: (body) => http.post('/auth/login', body, { auth: false }),
  register: (body) => http.post('/auth/register', body, { auth: false }),
  me: () => http.get('/auth/me'),
  logout: () => http.post('/auth/logout'),
}

export const metaApi = {
  get: () => http.get('/meta', { auth: false }),
}

export const preferenceApi = {
  get: () => http.get('/preferences'),
  update: (body) => http.put('/preferences', body),
}

export const ingredientApi = {
  list: (params) => http.get('/ingredients', { query: params }),
  create: (body) => http.post('/ingredients', body),
  update: (id, body) => http.put(`/ingredients/${id}`, body),
  remove: (id) => http.delete(`/ingredients/${id}`),
}

export const dashboardApi = {
  get: (signal) => http.get('/dashboard', { signal }),
}

export const fridgeApi = {
  list: (params, signal) => http.get('/fridge/items', { query: params, signal }),
  create: (body) => http.post('/fridge/items', body),
  update: (id, body) => http.put(`/fridge/items/${id}`, body),
  remove: (id) => http.delete(`/fridge/items/${id}`),
}

export const recipeApi = {
  list: (params, signal) => http.get('/recipes', { query: params, signal }),
  get: (id, signal) => http.get(`/recipes/${id}`, { signal }),
}

export const favoriteApi = {
  list: (signal) => http.get('/favorites', { signal }),
  add: (recipeId) => http.post(`/favorites/${recipeId}`),
  remove: (recipeId) => http.delete(`/favorites/${recipeId}`),
}

export const shoppingApi = {
  list: (signal) => http.get('/shopping-list', { signal }),
  add: (body) => http.post('/shopping-list/items', body),
  updateQuantity: (id, quantity) => http.put(`/shopping-list/items/${id}`, { quantity }),
  setChecked: (id, checked) => http.patch(`/shopping-list/items/${id}/checked`, { checked }),
  remove: (id) => http.delete(`/shopping-list/items/${id}`),
  addFromRecipe: (recipeId) => http.post(`/shopping-list/from-recipe/${recipeId}`),
  restock: () => http.post('/shopping-list/restock'),
}

export const recommendationApi = {
  list: (limit = 12, signal) => http.get('/recommendations', { query: { limit }, signal }),
}
