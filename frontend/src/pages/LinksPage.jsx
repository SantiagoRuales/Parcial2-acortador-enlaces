import { useState, useEffect, useCallback } from 'react'
import { linkService } from '../services/linkService'
import LinkTable from '../components/LinkTable'

export default function LinksPage({ addToast }) {
  const [links, setLinks] = useState([])
  const [loading, setLoading] = useState(true)

  const fetchLinks = useCallback(async () => {
    setLoading(true)
    try {
      const data = await linkService.getAllLinks()
      setLinks(data)
    } catch (err) {
      addToast('error', 'Error', 'No se pudieron cargar los enlaces. ¿Está el backend activo?')
    } finally {
      setLoading(false)
    }
  }, [addToast])

  useEffect(() => {
    fetchLinks()
  }, [fetchLinks])

  const handleDelete = async (code) => {
    try {
      await linkService.deleteLink(code)
      setLinks(prev => prev.filter(l => l.shortCode !== code))
      addToast('success', 'Eliminado', `El enlace "${code}" fue eliminado correctamente.`)
    } catch (err) {
      const message = err?.response?.data?.message || 'Error al eliminar el enlace'
      addToast('error', 'Error', message)
      throw err // Para que el botón salga de estado de carga
    }
  }

  return (
    <div style={{ animation: 'fadeIn 0.4s ease' }}>
      <div className="page-header">
        <h1>ACORTADOR DE ENLACES</h1>
        <p>Historial de todos tus enlaces acortados.</p>
      </div>

      {/* Header de sección */}
      <div style={{
        display: 'flex',
        justifyContent: 'space-between',
        alignItems: 'center',
        marginBottom: '1.25rem'
      }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
          <h2 style={{ fontSize: '1rem', fontWeight: 600, color: 'var(--text-secondary)' }}>
            {loading ? 'Cargando...' : `${links.length} enlace${links.length !== 1 ? 's' : ''}`}
          </h2>
          {!loading && (
            <span className="badge badge-purple">
              📦 Caché Redis activo
            </span>
          )}
        </div>

        <button
          className="btn btn-sm btn-icon"
          onClick={fetchLinks}
          disabled={loading}
          title="Actualizar lista"
          id="btn-refresh"
          aria-label="Actualizar lista de enlaces"
        >
          {loading ? <span className="spinner" style={{ width: 14, height: 14, borderWidth: 2 }} /> : '🔄'}
        </button>
      </div>

      {/* Tabla */}
      <div className="card" style={{ padding: 0, overflow: 'hidden' }}>
        <LinkTable links={links} onDelete={handleDelete} loading={loading} />
      </div>
    </div>
  )
}
