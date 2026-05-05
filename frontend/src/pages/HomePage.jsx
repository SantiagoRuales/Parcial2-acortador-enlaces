import { useNavigate } from 'react-router-dom'
import LinkForm from '../components/LinkForm'

export default function HomePage({ addToast }) {
  const navigate = useNavigate()

  const handleSuccess = () => {
    // Pequeño delay para que el usuario vea el resultado antes de navegar
  }

  return (
    <div style={{ animation: 'fadeIn 0.4s ease' }}>
      <div className="page-header">
        <h1>ACORTADOR DE ENLACES</h1>
        <p>Transforma URLs largas en enlaces cortos y memorables. Rápido, simple y potente.</p>
      </div>

      <div style={{ maxWidth: 640, margin: '0 auto' }}>
        <LinkForm addToast={addToast} onSuccess={handleSuccess} />

        {/* Info badges */}
        <div style={{
          display: 'flex',
          gap: '0.75rem',
          justifyContent: 'center',
          marginTop: '1.5rem',
          flexWrap: 'wrap'
        }}>
          <span className="badge badge-purple">⚡ Asíncrono</span>
          <span className="badge badge-purple">🗄️ MySQL + MongoDB + Redis</span>
          <span className="badge badge-purple">🏗️ Arquitectura Hexagonal</span>
        </div>
      </div>

      {/* CTA para ver enlaces */}
      <div style={{ textAlign: 'center', marginTop: '3rem' }}>
        <button
          className="btn btn-primary"
          id="btn-ver-enlaces"
          onClick={() => navigate('/enlaces')}
          style={{ background: 'transparent', border: '1px solid var(--border-color)', boxShadow: 'none' }}
        >
          Ver todos los enlaces →
        </button>
      </div>
    </div>
  )
}
