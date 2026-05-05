import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  headers: { 'Content-Type': 'application/json' },
  timeout: 10000,
})

export const linkService = {
  /**
   * Crea un nuevo enlace acortado.
   * Lanza error si la URL tiene ≤ 50 caracteres (respuesta 400 del backend).
   */
  async createLink(data) {
    const response = await api.post('/links', data)
    return response.data
  },

  /**
   * Obtiene todos los enlaces (con caché Redis en el backend).
   */
  async getAllLinks() {
    const response = await api.get('/links')
    return response.data
  },

  /**
   * Obtiene un enlace por su código corto.
   */
  async getLinkByCode(code) {
    const response = await api.get(`/links/${code}`)
    return response.data
  },

  /**
   * Elimina un enlace por su código corto.
   */
  async deleteLink(code) {
    await api.delete(`/links/${code}`)
  },
}
