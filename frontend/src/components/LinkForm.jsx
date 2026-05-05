import { useState } from 'react'
import { linkService } from '../services/linkService'

// Regex para validar URLs — acepta dominios normales y localhost
const URL_REGEX = /^https?:\/\/(localhost(:\d+)?|(www\.)?[-a-zA-Z0-9@:%._+~#=]{1,256}\.[a-zA-Z0-9()]{1,6})\b([-a-zA-Z0-9()@:%_+.~#?&/=]*)$/

const countWords = (text) => {
  return text.trim().split(/\s+/).filter(w => w.length > 0).length
}

export default function LinkForm({ addToast, onSuccess }) {
  const [originalUrl, setOriginalUrl] = useState('')
  const [imageUrl, setImageUrl] = useState('')
  const [description, setDescription] = useState('')
  const [loading, setLoading] = useState(false)
  const [shortUrlGenerated, setShortUrlGenerated] = useState(false)
  const [copied, setCopied] = useState(false)

  // ---- Validaciones en tiempo real ----
  const urlError = originalUrl.length > 0 && !URL_REGEX.test(originalUrl.trim())
    ? 'Debe ser una URL válida (ej: https://www.ejemplo.com)'
    : null

  // Campo 2: solo valida que sea URL válida (acepta cualquier tipo: jpg, png, svg, webp, gif, etc.)
  const imageUrlError = imageUrl.length > 0 && !URL_REGEX.test(imageUrl.trim())
    ? 'Debe ser una URL válida (ej: https://sitio.com/imagen.jpg)'
    : null

  const wordCount = countWords(description)
  const charCount = description.length
  const descError = description.length > 0
    ? wordCount < 5
      ? `Mínimo 5 palabras (actualmente: ${wordCount})`
      : charCount > 500
        ? `Máximo 500 caracteres (actualmente: ${charCount})`
        : null
    : null

  const isFormValid =
    originalUrl.trim().length > 0 &&
    URL_REGEX.test(originalUrl.trim()) &&
    imageUrl.trim().length > 0 &&
    URL_REGEX.test(imageUrl.trim()) &&
    description.trim().length > 0 &&
    wordCount >= 5 &&
    charCount <= 500

  // ---- Submit ----
  const handleSubmit = async (e) => {
    e.preventDefault()
    if (!isFormValid || shortUrlGenerated) return

    setLoading(true)
    try {
      const data = await linkService.createLink({
        originalUrl: originalUrl.trim(),
        imageUrl: imageUrl.trim(),
        description: description.trim(),
      })

      // INDICACIÓN DEL PROFESOR:
      // "el primer campo debe mostrar inmediatamente el enlace acortado"
      setOriginalUrl(data.shortUrl)
      setShortUrlGenerated(true)
      addToast('success', '¡Enlace acortado!', 'Copia la URL del primer campo y pégala en el navegador.')
      if (onSuccess) onSuccess()

    } catch (err) {
      const message = err?.response?.data?.message || 'Error al acortar el enlace. Intenta de nuevo.'
      addToast('error', 'Error', message)
    } finally {
      setLoading(false)
    }
  }

  // ---- Copiar URL acortada ----
  const handleCopy = async () => {
    await navigator.clipboard.writeText(originalUrl)
    setCopied(true)
    addToast('success', 'Copiado', 'URL acortada copiada al portapapeles.')
    setTimeout(() => setCopied(false), 2000)
  }

  // ---- Limpiar formulario para nuevo enlace ----
  const handleReset = () => {
    setOriginalUrl('')
    setImageUrl('')
    setDescription('')
    setShortUrlGenerated(false)
    setCopied(false)
  }

  return (
    <div className="card">
      <form onSubmit={handleSubmit} noValidate id="link-form">

        {/* ── CAMPO 1: URL original / URL acortada ── */}
        <div className="form-group">
          <label htmlFor="originalUrl" className="form-label">
            {shortUrlGenerated ? '✅ Enlace Acortado' : 'Enlace del sitio web'}{' '}
            <span style={{ color: 'var(--accent-red)' }}>*</span>
          </label>

          <div style={{ position: 'relative', display: 'flex', gap: '0.5rem' }}>
            <input
              id="originalUrl"
              name="originalUrl"
              type="url"
              className={`form-input ${urlError ? 'error' : ''} ${shortUrlGenerated ? 'url-shortened' : ''}`}
              placeholder="https://www.sitio-web-ejemplo.com/pagina"
              value={originalUrl}
              onChange={(e) => {
                setOriginalUrl(e.target.value)
                setShortUrlGenerated(false)
              }}
              readOnly={shortUrlGenerated}
              style={shortUrlGenerated ? {
                color: 'var(--accent-green)',
                fontWeight: '600',
                background: 'rgba(16,185,129,0.08)',
                borderColor: 'rgba(16,185,129,0.4)',
                cursor: 'default',
                flex: 1,
              } : { flex: 1 }}
            />
            {shortUrlGenerated && (
              <button
                type="button"
                id="btn-copiar-url"
                className="btn btn-sm"
                onClick={handleCopy}
                style={{
                  background: copied ? 'rgba(16,185,129,0.2)' : 'var(--gradient-primary)',
                  color: 'white',
                  flexShrink: 0,
                  whiteSpace: 'nowrap',
                }}
                title="Copiar URL acortada"
              >
                {copied ? '✅ Copiado' : '📋 Copiar'}
              </button>
            )}
          </div>

          {/* Mensajes de estado */}
          {urlError && (
            <p className="url-hint short">⚠️ {urlError}</p>
          )}
          {shortUrlGenerated && (
            <p className="url-hint ok">
              ✅ Copia esta URL y pégala en cualquier pestaña del navegador para ir al sitio original
            </p>
          )}
        </div>

        {/* ── CAMPO 2: URL de imagen ── */}
        <div className="form-group">
          <label htmlFor="imageUrl" className="form-label">
            Enlace de imagen relacionada <span style={{ color: 'var(--accent-red)' }}>*</span>
          </label>
          <input
            id="imageUrl"
            name="imageUrl"
            type="url"
            className={`form-input ${imageUrlError ? 'error' : ''}`}
            placeholder="https://sitio.com/imagen.jpg (acepta jpg, png, svg, gif, webp...)"
            value={imageUrl}
            onChange={(e) => setImageUrl(e.target.value)}
            disabled={shortUrlGenerated}
          />
          {imageUrlError && (
            <p className="url-hint short">⚠️ {imageUrlError}</p>
          )}
        </div>

        {/* ── CAMPO 3: Descripción ── */}
        <div className="form-group">
          <label htmlFor="description" className="form-label">
            Descripción del enlace <span style={{ color: 'var(--accent-red)' }}>*</span>
          </label>
          <textarea
            id="description"
            name="description"
            className={`form-textarea ${descError ? 'error' : ''}`}
            placeholder="Escribe una descripción (mínimo 5 palabras, máximo 500 caracteres)..."
            value={description}
            onChange={(e) => setDescription(e.target.value)}
            maxLength={600}
            disabled={shortUrlGenerated}
          />
          {/* Contador de palabras/chars */}
          <div style={{ display: 'flex', justifyContent: 'space-between', marginTop: '0.35rem' }}>
            {descError ? (
              <p className="url-hint short" style={{ margin: 0 }}>⚠️ {descError}</p>
            ) : description.length > 0 ? (
              <p className="url-hint ok" style={{ margin: 0 }}>
                ✅ {wordCount} palabras
              </p>
            ) : (
              <span />
            )}
            <span style={{
              fontSize: '0.78rem',
              color: charCount > 500 ? 'var(--accent-red)' : 'var(--text-secondary)'
            }}>
              {charCount}/500
            </span>
          </div>
        </div>

        {/* ── BOTONES ── */}
        {!shortUrlGenerated ? (
          <button
            type="submit"
            id="btn-acortar"
            className="btn btn-primary"
            disabled={loading || !isFormValid}
            style={{ width: '100%', marginTop: '0.75rem' }}
          >
            {loading ? (
              <><span className="spinner" /> Acortando...</>
            ) : (
              <><span>🔗</span> ACORTAR</>
            )}
          </button>
        ) : (
          <button
            type="button"
            id="btn-nuevo"
            className="btn"
            onClick={handleReset}
            style={{
              width: '100%',
              marginTop: '0.75rem',
              background: 'rgba(108,99,255,0.1)',
              color: 'var(--accent-secondary)',
              border: '1px solid var(--border-color)'
            }}
          >
            <span>➕</span> Acortar otro enlace
          </button>
        )}
      </form>
    </div>
  )
}
