import { useState, useEffect } from 'react';
import { Sparkles, X, Send, Bot, UserRound } from 'lucide-react';
import './Chatbot.css';

const CHAT_API = 'http://localhost:8081/api/chatbot';

export default function Chatbot({ abrir = false, onCerrar, textoBoton = 'NOVA AI' }) {
  const [abierto, setAbierto] = useState(false);
  const [mensaje, setMensaje] = useState('');
  const [mensajes, setMensajes] = useState([
    {
      tipo: 'bot',
      texto: '¡Hola! Soy NOVA AI, tu asistente institucional. ¿Qué información necesitas hoy?'
    }
  ]);
  const [cargando, setCargando] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    if (abrir) setAbierto(true);
  }, [abrir]);

  const cerrarChat = () => {
    setAbierto(false);
    if (onCerrar) onCerrar();
  };

  const enviarMensaje = async (e) => {
    e.preventDefault();
    const pregunta = mensaje.trim();
    if (!pregunta || cargando) return;

    setMensajes(prev => [...prev, { tipo: 'user', texto: pregunta }]);
    setMensaje('');
    setCargando(true);
    setError('');

    try {
      const response = await fetch(CHAT_API, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ mensaje: pregunta })
      });

      if (!response.ok) {
        throw new Error(`Error del servidor: ${response.status}`);
      }

      const data = await response.json();
      if (!data.respuesta) {
        throw new Error('NOVA AI no devolvió una respuesta.');
      }

      setMensajes(prev => [...prev, { tipo: 'bot', texto: data.respuesta }]);
    } catch (err) {
      setError(
        err.message === 'Failed to fetch'
          ? 'No se pudo conectar con NOVA AI. Comprueba que student-service y Ollama estén activos.'
          : err.message
      );
    } finally {
      setCargando(false);
    }
  };

  return (
    <>
      {!abierto && (
        <button
          className="ai-floating-button"
          onClick={() => setAbierto(true)}
          aria-label="Abrir NOVA AI"
          type="button"
        >
          <Sparkles size={21} />
          <span>{textoBoton}</span>
        </button>
      )}

      {abierto && (
        <section className="nova-chat">
          <header className="nova-chat-header">
            <div className="nova-chat-brand">
              <div className="nova-chat-icon"><Sparkles size={20} /></div>
              <div>
                <strong>NOVA AI</strong>
                <span>ASISTENTE INSTITUCIONAL</span>
              </div>
            </div>
            <button onClick={cerrarChat} aria-label="Cerrar chat" type="button">
              <X size={20} />
            </button>
          </header>

          <div className="nova-chat-messages">
            {mensajes.map((item, index) => (
              <div key={index} className={`nova-message ${item.tipo}`}>
                <div className="nova-message-avatar">
                  {item.tipo === 'bot' ? <Bot size={17} /> : <UserRound size={17} />}
                </div>
                <p>{item.texto}</p>
              </div>
            ))}
            {cargando && <div className="nova-typing">NOVA AI está pensando...</div>}
            {error && <p className="nova-chat-error">{error}</p>}
          </div>

          <form className="nova-chat-form" onSubmit={enviarMensaje}>
            <input
              value={mensaje}
              onChange={e => setMensaje(e.target.value)}
              placeholder="Escribe tu pregunta..."
              disabled={cargando}
            />
            <button
              type="submit"
              disabled={cargando || !mensaje.trim()}
              aria-label="Enviar mensaje"
            >
              <Send size={18} />
            </button>
          </form>
        </section>
      )}
    </>
  );
}
