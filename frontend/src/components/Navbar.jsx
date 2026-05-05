import { NavLink } from 'react-router-dom'

export default function Navbar() {
  return (
    <nav className="navbar" role="navigation" aria-label="Navegación principal">
      <NavLink to="/" className="navbar-brand" aria-label="Inicio">
        <div className="navbar-logo-icon" aria-hidden="true">🔗</div>
        <span className="navbar-title">Acortador de Enlaces</span>
      </NavLink>

      <ul className="navbar-nav" role="list">
        <li>
          <NavLink
            to="/"
            end
            className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}
            id="nav-home"
          >
            HOME
          </NavLink>
        </li>
        <li>
          <NavLink
            to="/enlaces"
            className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}
            id="nav-enlaces"
          >
            ENLACES
          </NavLink>
        </li>
      </ul>
    </nav>
  )
}
