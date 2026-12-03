
import { useState } from 'react';
import { GraduationCap, LockKeyhole, UserRound } from 'lucide-react';
import './Login.css';
import {
  obtenerMensajeError,
  obtenerMensajeConexion
} from './utils/apiError.js';

const API_AUTH = 'http://localhost:8082/api/auth/login';

function Login({ onLogin }) {
  const [usuario, setUsuario] = useState('');
  const [contrasena, setContrasena] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      const response = await fetch(API_AUTH, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({ usuario, contrasena }),
      });

      if (!response.ok) {
        let mensajePorDefecto = 'No se pudo iniciar sesión. Inténtalo nuevamente.';

        if (response.status === 401) {
          mensajePorDefecto = 'Usuario o contraseña incorrectos.';
        } else if (response.status === 403) {
          mensajePorDefecto = 'No tienes permisos para acceder al sistema.';
        } else if (response.status >= 500) {
          mensajePorDefecto = 'Ocurrió un error en el servidor. Inténtalo más tarde.';
        }

        throw new Error(
          await obtenerMensajeError(response, mensajePorDefecto)
        );
      }

      let data;

      try {
        data = await response.json();
      } catch {
        throw new Error('El servidor devolvió una respuesta inválida.');
      }

      if (!data.token || !data.rol) {
        throw new Error(
          'El servidor no devolvió los datos de autenticación esperados.'
        );
      }

      onLogin(data);

    } catch (err) {
      setError(obtenerMensajeConexion(err));
    } finally {
      setLoading(false);
    }
  };

  return (
    <main className="login-page">
      <section className="login-card">
        <div className="login-brand">
          <div className="login-brand-symbol">N</div>
          <div>
            <strong>NOVA</strong>
            <span>UNIVERSITY SYSTEM</span>
          </div>
        </div>

        <div className="login-heading">
          <div className="login-icon">
            <GraduationCap size={25} />
          </div>
          <span>PORTAL INSTITUCIONAL</span>
          <h1>Bienvenido a NOVA</h1>
          <p>Accede a tu espacio universitario.</p>
        </div>

        <form onSubmit={handleSubmit} className="login-form">
          <label>
            Usuario o correo institucional
            <div className="login-input-wrap">
              <UserRound size={18} />
              <input
                type="text"
                value={usuario}
                onChange={(e) => setUsuario(e.target.value)}
                placeholder="Ingresa tu usuario"
                autoComplete="username"
                required
              />
            </div>
          </label>

          <label>
            Contraseña
            <div className="login-input-wrap">
              <LockKeyhole size={18} />
              <input
                type="password"
                value={contrasena}
                onChange={(e) => setContrasena(e.target.value)}
                placeholder="Ingresa tu contraseña"
                autoComplete="current-password"
                required
              />
            </div>
          </label>

          {error && <p className="login-error">{error}</p>}

          <button type="submit" disabled={loading}>
            {loading ? 'Iniciando sesión...' : 'Iniciar sesión'}
          </button>
        </form>

        <p className="login-footer">
          © 2026 Universidad NOVA · INNOVATION THROUGH KNOWLEDGE
        </p>
      </section>
    </main>
  );
}

export default Login;
