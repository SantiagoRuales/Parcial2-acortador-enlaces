import { useState } from 'react'
import { linkService } from '../services/linkService'

export default function LinkTable({ links, onDelete, loading }) {
  const [deletingCode, setDeletingCode] = useState(null)
  const [copiedCode, setCopiedCode] = useState(null)

  const handleDelete = async (code) => {
    if (!window.confirm(`¿Eliminar el enlace con código "${code}"?`)) return
    setDeletingCode(code)
    try {
      await onDelete(code)
    } finally {
      setDeletingCode(null)
    }
  }

  const handleCopy = async (url, code) => {
    await navigator.clipboard.writeText(url)
    setCopiedCode(code)
    setTimeout(() => setCopiedCode(null), 2000)
  }

  if (loading) {
    return (
      <div style={{ textAlign: 'center', padding: '4rem 2rem' }}>
        <div className="spinner" style={{ margin: '0 auto 1rem', width: 32, height: 32, borderWidth: 3 }} />
        <p style={{ color: 'var(--text-secondary)' }}>Cargando enlaces...</p>
      </div>
    )
  }

  if (!links || links.length === 0) {
    return (
      <div className="empty-state">
        <div className="empty-state-icon">🔗</div>
        <h3>No hay enlaces aún</h3>
        <p>Crea tu primer enlace acortado en la página principal.</p>
      </div>
    )
  }

  return (
    <div className="table-wrapper">
      <table className="links-table" aria-label="Tabla de enlaces acortados">
        <thead>
          <tr>
            <th scope="col">ENLACE ORIGINAL</th>
            <th scope="col">IMAGEN</th>
            <th scope="col">DESCRIPCIÓN</th>
            <th scope="col">ENLACE ACORTADO</th>
            <th scope="col">ACCIONES</th>
          </tr>
        </thead>
        <tbody>
          {links.map((link) => (
            <tr key={link.shortCode} id={`row-${link.shortCode}`}>
              {/* URL Original */}
              <td>
                <div className="cell-url" title={link.originalUrl}>
                  <a
                    href={link.originalUrl}
                    target="_blank"
                    rel="noopener noreferrer"
                    style={{ color: 'var(--text-secondary)', textDecoration: 'none' }}
                  >
                    {link.originalUrl}
                  </a>
                </div>
              </td>

              {/* Imagen */}
              <td>
                {link.imageUrl ? (
                  <div className="cell-image">
                    <img
                      src={link.imageUrl}
                      alt="Imagen del enlace"
                      onError={(e) => { e.target.style.display = 'none' }}
                    />
                  </div>
                ) : (
                  <div className="cell-image-placeholder" title="Sin imagen">🖼️</div>
                )}
              </td>

              {/* Descripción */}
              <td>
                <div className="cell-desc" title={link.description}>
                  {link.description || <span style={{ opacity: 0.4, fontStyle: 'italic' }}>Sin descripción</span>}
                </div>
              </td>

              {/* URL Acortada */}
              <td>
                <div className="cell-short-url">
                  <a href={link.shortUrl} target="_blank" rel="noopener noreferrer">
                    {link.shortUrl}
                    <span style={{ fontSize: '0.75rem' }}>↗</span>
                  </a>
                </div>
              </td>

              {/* Acciones */}
              <td>
                <div className="cell-actions">
                  <button
                    className="btn btn-sm btn-icon"
                    onClick={() => handleCopy(link.shortUrl, link.shortCode)}
                    title="Copiar enlace acortado"
                    aria-label={`Copiar enlace ${link.shortCode}`}
                    id={`btn-copy-${link.shortCode}`}
                  >
                    {copiedCode === link.shortCode ? '✅' : '📋'}
                  </button>

                  <button
                    className="btn btn-sm btn-danger"
                    onClick={() => handleDelete(link.shortCode)}
                    disabled={deletingCode === link.shortCode}
                    title="Eliminar enlace"
                    aria-label={`Eliminar enlace ${link.shortCode}`}
                    id={`btn-delete-${link.shortCode}`}
                  >
                    {deletingCode === link.shortCode ? (
                      <span className="spinner" style={{ width: 14, height: 14, borderWidth: 2 }} />
                    ) : '🗑️'}
                  </button>
                </div>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}
