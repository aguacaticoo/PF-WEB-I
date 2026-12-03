import {
  LayoutDashboard,
  GraduationCap,
  ClipboardList,
  BookOpen,
  Users,
  CalendarDays,
  MapPin,
  Settings,
  Search,
  Bell,
  ChevronDown,
  ArrowUpRight,
  ArrowRight,
  Sparkles,
  UserRound,
  Clock3,
  CircleHelp,
  MoreHorizontal,
  Menu,
  X,
  Command,
  Pencil,
} from 'lucide-react';
import Login from './Login.jsx';
import { useState, useEffect } from 'react';
import './App.css';
import Chatbot from './Chatbot.jsx';
import { obtenerMensajeError, obtenerMensajeConexion } from './utils/apiError.js';

async function fetchConError(...args) {
  let response;

  try {
    response = await fetch(...args);
  } catch (error) {
    throw new Error(obtenerMensajeConexion(error));
  }

  if (!response.ok) {
    const mensaje = await obtenerMensajeError(
      response,
      `No se pudo completar la solicitud (HTTP ${response.status}).`
    );
    throw new Error(mensaje);
  }

  return response;
}

const navigation = [
  { label: 'Dashboard', icon: LayoutDashboard },
  { label: 'Estudiantes', icon: GraduationCap },
  { label: 'Admisiones', icon: ClipboardList },
  { label: 'Carreras', icon: BookOpen },
  { label: 'Docentes', icon: Users },
  { label: 'Horarios', icon: CalendarDays },
  { label: 'Recintos', icon: MapPin },
];

function AdminDashboard({ user, onLogout }) 
{  const [activePage, setActivePage] = useState('Dashboard');
  const rolActual = (user.rol || '').toLowerCase();
  const esAdministrador = rolActual === 'administrador';
  const esEstudiante = rolActual === 'estudiante';
  const nombreVisible = user.nombre_usuario || (esEstudiante ? 'Estudiante' : 'Docente');
  const idEstudiante = user.idEstudiante ?? user.estudiante?.idEstudiante ?? user.perfil?.idEstudiante ?? user.id_estudiante;
  const idDocente = user.idDocente ?? user.docente?.idDocente ?? user.perfil?.idDocente ?? user.id_docente;
  const navegacionRol = esEstudiante
    ? [
        { label: 'Dashboard', icon: LayoutDashboard },
        { label: 'Mi carrera', icon: GraduationCap },
        { label: 'Mis asignaturas', icon: BookOpen },
        { label: 'Mi horario', icon: CalendarDays },
        { label: 'Mis calificaciones', icon: ClipboardList },
      ]
    : [
        { label: 'Dashboard', icon: LayoutDashboard },
        { label: 'Mis secciones', icon: BookOpen },
        { label: 'Mis estudiantes', icon: GraduationCap },
        { label: 'Mi horario', icon: CalendarDays },
        { label: 'Calificaciones', icon: ClipboardList },
      ];
  const navegacionVisible = esAdministrador ? navigation : navegacionRol;
  const [horarioPersonal, setHorarioPersonal] = useState([]);
  const [cargandoHorario, setCargandoHorario] = useState(false);
  const [errorHorario, setErrorHorario] = useState('');
  const [estudiantesDocente, setEstudiantesDocente] = useState([]);
  const [cargandoEstudiantesDocente, setCargandoEstudiantesDocente] = useState(false);
  const [errorEstudiantesDocente, setErrorEstudiantesDocente] = useState('');
  const [seccionesDocente, setSeccionesDocente] = useState([]);
  const [cargandoSeccionesDocente, setCargandoSeccionesDocente] = useState(false);
  const [errorSeccionesDocente, setErrorSeccionesDocente] = useState('');
  const [calificacionesSeccion, setCalificacionesSeccion] = useState([]);
  const [editandoCalificacion, setEditandoCalificacion] = useState({});

  // Módulo de evaluaciones y calificaciones
  const [idSeccionCalificaciones, setIdSeccionCalificaciones] = useState('');
  const [evaluaciones, setEvaluaciones] = useState([]);
  const [idEvaluacionSeleccionada, setIdEvaluacionSeleccionada] = useState('');
  const [calificaciones, setCalificaciones] = useState([]);
  const [cargandoEvaluaciones, setCargandoEvaluaciones] = useState(false);
  const [cargandoCalificaciones, setCargandoCalificaciones] = useState(false);
  const [errorCalificaciones, setErrorCalificaciones] = useState('');
  const [mensajeCalificaciones, setMensajeCalificaciones] = useState('');
  const [guardandoNota, setGuardandoNota] = useState(null);
  const [notasEditadas, setNotasEditadas] = useState({});
  const [estudiantesSeccion, setEstudiantesSeccion] = useState([]);
  const [idDetalleSeleccionado, setIdDetalleSeleccionado] = useState('');
  const [notaNueva, setNotaNueva] = useState('');
  const [observacionNueva, setObservacionNueva] = useState('');
  const [guardandoNotaNueva, setGuardandoNotaNueva] = useState(false);
  const [nuevaEvaluacion, setNuevaEvaluacion] = useState({ nombre: '', descripcion: '', ponderacion: '20', notaMaxima: '100', fechaEvaluacion: '' });
  const [guardandoEvaluacion, setGuardandoEvaluacion] = useState(false);
  const inscripcionesEstudiante = Array.isArray(user.inscripciones)
    ? user.inscripciones
    : [];
  const claveInscripcionesEstudiante = inscripcionesEstudiante
    .map((item) => item.idDetalle ?? item.id_detalle)
    .filter((id) => id != null)
    .join(',');

  // Datos del plan de estudio del estudiante
  const [pensumEstudiante, setPensumEstudiante] = useState(null);
  const [cargandoPensum, setCargandoPensum] = useState(false);
  const [errorPensum, setErrorPensum] = useState('');

  const [dashboardSummary, setDashboardSummary] = useState({
    estudiantes: 0,
    docentes: 0,
    carreras: 0,
    asignaturas: 0,
  });
  const [loadingDashboard, setLoadingDashboard] = useState(true);
  const [dashboardError, setDashboardError] = useState('');

  useEffect(() => {
  const cargarResumen = async () => {
    try {
      setLoadingDashboard(true);
      setDashboardError('');

      const response = await fetchConError(
        'http://localhost:8081/api/dashboard/resumen'
      );

      if (!response.ok) {
        throw new Error('No se pudieron cargar las estadísticas.');
      }

      const data = await response.json();
      setDashboardSummary(data);

    } catch (error) {
      setDashboardError(error.message);
    } finally {
      setLoadingDashboard(false);
    }
  };

  cargarResumen();
}, []);

  useEffect(() => {
    if (esAdministrador || !['Dashboard', 'Mi horario', 'Mis asignaturas', 'Mis secciones', 'Mis estudiantes', 'Calificaciones'].includes(activePage)) return;
    const identificador = esEstudiante ? idEstudiante : idDocente;
    if (!identificador) {
      setHorarioPersonal([]);
      setErrorHorario('La cuenta no incluye el identificador académico necesario para consultar el horario.');
      return;
    }
    let cancelado = false;
    const cargarHorario = async () => {
      setCargandoHorario(true);
      setErrorHorario('');
      try {
        const tipo = esEstudiante ? 'estudiante' : 'docente';
        const response = await fetchConError(`http://localhost:8084/api/horarios/${tipo}/${identificador}`);
        if (!response.ok) throw new Error(`No se pudo cargar el horario (${response.status}).`);
        const data = await response.json();
        if (!cancelado) setHorarioPersonal(Array.isArray(data) ? data : data.value ?? []);
      } catch (error) {
        if (!cancelado) setErrorHorario(error.message);
      } finally {
        if (!cancelado) setCargandoHorario(false);
      }
    };
    cargarHorario();
    return () => { cancelado = true; };
  }, [activePage, esAdministrador, esEstudiante, idEstudiante, idDocente]);

  // Cargar las secciones asignadas al docente desde el servicio académico.
  useEffect(() => {
    if (esAdministrador || esEstudiante || !['Mis secciones', 'Mis estudiantes', 'Calificaciones'].includes(activePage)) return;
    if (!idDocente) {
      setSeccionesDocente([]);
      setErrorSeccionesDocente('La cuenta no incluye el identificador del docente.');
      return;
    }
    let cancelado = false;
    const cargarSeccionesDocente = async () => {
      setCargandoSeccionesDocente(true);
      setErrorSeccionesDocente('');
      try {
        const response = await fetchConError(`http://localhost:8082/api/asignaciones/docente/${idDocente}`);
        const data = await response.json();
        const items = Array.isArray(data) ? data : data.value ?? [];
        if (!cancelado) setSeccionesDocente(items);
      } catch (error) {
        if (!cancelado) {
          setSeccionesDocente([]);
          setErrorSeccionesDocente(error.message);
        }
      } finally {
        if (!cancelado) setCargandoSeccionesDocente(false);
      }
    };
    cargarSeccionesDocente();
    return () => { cancelado = true; };
  }, [activePage, esAdministrador, esEstudiante, idDocente]);

  // Cargar los estudiantes de todas las secciones asignadas al docente.
  useEffect(() => {
    if (esAdministrador || esEstudiante || activePage !== 'Mis estudiantes') return;
    if (cargandoSeccionesDocente) return;
    const obtenerIdSeccion = (item) => item.idSeccion ?? item.id_seccion ?? item.seccion?.idSeccion ?? item.seccion?.id_seccion;
    const idsSecciones = [...new Set(seccionesDocente.map(obtenerIdSeccion).filter((id) => id != null).map(String))];
    if (idsSecciones.length === 0) {
      setEstudiantesDocente([]);
      if (!errorSeccionesDocente) setErrorEstudiantesDocente('No se encontraron secciones asignadas a tu usuario.');
      return;
    }
    let cancelado = false;
    const cargarEstudiantes = async () => {
      setCargandoEstudiantesDocente(true);
      setErrorEstudiantesDocente('');
      try {
        const respuestas = await Promise.all(idsSecciones.map(async (idSeccion) => {
          const response = await fetchConError(`http://localhost:8082/api/calificaciones/seccion/${idSeccion}/estudiantes`);
          const data = await response.json();
          const items = Array.isArray(data) ? data : data.value ?? [];
          const seccion = seccionesDocente.find((item) => String(obtenerIdSeccion(item)) === idSeccion);
          const codigo = seccion?.codigoSeccion ?? seccion?.codigo_seccion ?? seccion?.seccion?.codigoSeccion ?? seccion?.seccion?.codigo_seccion ?? `Sección ${idSeccion}`;
          return items.map((item) => ({ ...item, codigoSeccion: item.codigoSeccion ?? item.codigo_seccion ?? codigo }));
        }));
        if (!cancelado) {
          const todos = respuestas.flat();
          const unicos = [...new Map(todos.map((item, index) => [item.idDetalle ?? item.id_detalle ?? `${item.matricula ?? item.idEstudiante ?? item.id_estudiante}-${item.codigoSeccion}-${index}`, item])).values()];
          setEstudiantesDocente(unicos);
        }
      } catch (error) {
        if (!cancelado) {
          setEstudiantesDocente([]);
          setErrorEstudiantesDocente(error.message);
        }
      } finally {
        if (!cancelado) setCargandoEstudiantesDocente(false);
      }
    };
    cargarEstudiantes();
    return () => { cancelado = true; };
  }, [activePage, esAdministrador, esEstudiante, seccionesDocente, cargandoSeccionesDocente, errorSeccionesDocente]);

  // Seleccionar automáticamente la primera sección asignada al docente.
  useEffect(() => {
    if (esAdministrador || esEstudiante || activePage !== 'Calificaciones' || cargandoSeccionesDocente) return;
    const primera = seccionesDocente[0];
    const primeraSeccion = primera?.idSeccion ?? primera?.id_seccion ?? primera?.seccion?.idSeccion ?? primera?.seccion?.id_seccion;
    if (primeraSeccion != null && !idSeccionCalificaciones) setIdSeccionCalificaciones(String(primeraSeccion));
  }, [activePage, esAdministrador, esEstudiante, seccionesDocente, cargandoSeccionesDocente, idSeccionCalificaciones]);

  useEffect(() => {
    if (activePage !== 'Calificaciones' || esAdministrador || esEstudiante || !idSeccionCalificaciones) return;
    let cancelado = false;
    const cargarEvaluaciones = async () => {
      setCargandoEvaluaciones(true);
      setErrorCalificaciones('');
      setMensajeCalificaciones('');
      try {
        const response = await fetchConError(`http://localhost:8082/api/evaluaciones/seccion/${idSeccionCalificaciones}`);
        if (!response.ok) throw new Error(`No se pudieron cargar las evaluaciones (${response.status}).`);
        const data = await response.json();
        if (!cancelado) {
          const todas = Array.isArray(data) ? data : data.value ?? [];
          const normalizar = (valor) => String(valor ?? '').normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase();
          const orden = ['primer parcial', 'segundo parcial', 'tercer parcial', 'asistencia'];
          const items = todas
            .filter((item) => orden.includes(normalizar(item.nombre)))
            .sort((a, b) => orden.indexOf(normalizar(a.nombre)) - orden.indexOf(normalizar(b.nombre)));
          setEvaluaciones(items);
          setIdEvaluacionSeleccionada(items.length ? String(items[0].idEvaluacion ?? items[0].id_evaluacion) : '');
        }
      } catch (error) {
        if (!cancelado) setErrorCalificaciones(error.message);
      } finally {
        if (!cancelado) setCargandoEvaluaciones(false);
      }
    };
    cargarEvaluaciones();
    return () => { cancelado = true; };
  }, [activePage, esAdministrador, esEstudiante, idSeccionCalificaciones]);

  useEffect(() => {
    if (activePage !== 'Calificaciones' || esAdministrador || esEstudiante || !idSeccionCalificaciones) {
      setEstudiantesSeccion([]);
      setIdDetalleSeleccionado('');
      return;
    }
    let cancelado = false;
    const cargarEstudiantesSeccion = async () => {
      setCargandoCalificaciones(true);
      setErrorCalificaciones('');
      try {
        const response = await fetchConError(`http://localhost:8082/api/calificaciones/seccion/${idSeccionCalificaciones}/estudiantes`);
        if (!response.ok) throw new Error(`No se pudieron cargar los estudiantes (${response.status}).`);
        const data = await response.json();
        if (!cancelado) {
          setEstudiantesSeccion(Array.isArray(data) ? data : data.value ?? []);
          setIdDetalleSeleccionado('');
        }
      } catch (error) {
        if (!cancelado) setErrorCalificaciones(error.message);
      } finally {
        if (!cancelado) setCargandoCalificaciones(false);
      }
    };
    cargarEstudiantesSeccion();
    return () => { cancelado = true; };
  }, [activePage, esAdministrador, esEstudiante, idSeccionCalificaciones]);

  // Consultar las notas de P1, P2, PA y AS para todos los estudiantes de la sección.
  useEffect(() => {
    if (activePage !== 'Calificaciones' || esAdministrador || esEstudiante || !idSeccionCalificaciones || evaluaciones.length === 0) {
      setCalificacionesSeccion([]);
      return;
    }
    let cancelado = false;
    const cargarNotasComponentes = async () => {
      setCargandoCalificaciones(true);
      setErrorCalificaciones('');
      try {
        const respuestas = await Promise.all(evaluaciones.map(async (evaluacion) => {
          const idEvaluacion = evaluacion.idEvaluacion ?? evaluacion.id_evaluacion;
          const response = await fetchConError(`http://localhost:8082/api/calificaciones/evaluacion/${idEvaluacion}`);
          const data = await response.json();
          return Array.isArray(data) ? data : data.value ?? [];
        }));
        if (!cancelado) setCalificacionesSeccion(respuestas.flat());
      } catch (error) {
        if (!cancelado) setErrorCalificaciones(error.message);
      } finally {
        if (!cancelado) setCargandoCalificaciones(false);
      }
    };
    cargarNotasComponentes();
    return () => { cancelado = true; };
  }, [activePage, esAdministrador, esEstudiante, idSeccionCalificaciones, evaluaciones]);

  // Consultar el plan de estudio y el pensum de la carrera del estudiante.
  useEffect(() => {
    if (!['Mi carrera', 'Mis calificaciones'].includes(activePage) || !esEstudiante) return;

    let cancelado = false;
    const cargarPensum = async () => {
      setCargandoPensum(true);
      setErrorPensum('');
      setPensumEstudiante(null);

      try {
        const carreraId =
          user.idCarrera ?? user.id_carrera ??
          user.carrera?.idCarrera ?? user.carrera?.id_carrera ??
          user.estudiante?.idCarrera ?? user.estudiante?.id_carrera ??
          user.perfil?.idCarrera ?? user.perfil?.id_carrera;

        const responsePlanes = await fetchConError('http://localhost:8082/api/planes-estudio');
        if (!responsePlanes.ok) {
          throw new Error(`No se pudieron consultar los planes de estudio (${responsePlanes.status}).`);
        }

        const respuestaPlanes = await responsePlanes.json();
        const planes = Array.isArray(respuestaPlanes) ? respuestaPlanes : respuestaPlanes.value ?? [];
        const planesActivos = planes.filter((plan) =>
          String(plan.estado ?? '').toLowerCase() === 'activo'
        );

        let planSeleccionado = carreraId != null
          ? planesActivos.find((plan) => String(plan.idCarrera ?? plan.id_carrera) === String(carreraId))
          : null;

        // Si la sesión no trae idCarrera, solo se usa el plan automáticamente
        // cuando existe un único plan activo, evitando mostrar una carrera ajena.
        if (carreraId == null && planesActivos.length === 1) {
          planSeleccionado = planesActivos[0];
        }

        if (!planSeleccionado) {
          throw new Error(carreraId == null
            ? 'Tu sesión no identifica la carrera y hay más de un plan activo. Incluye idCarrera en la respuesta del login para asociar el pensum correcto.'
            : 'No se encontró un plan de estudio activo para la carrera de tu expediente.');
        }

        const responsePensum = await fetchConError(`http://localhost:8082/api/planes-estudio/${planSeleccionado.idPlan ?? planSeleccionado.id_plan}/pensum`);
        if (!responsePensum.ok) {
          throw new Error(`No se pudo cargar el pensum (${responsePensum.status}).`);
        }

        const dataPensum = await responsePensum.json();
        if (!cancelado) setPensumEstudiante(dataPensum);
      } catch (error) {
        if (!cancelado) setErrorPensum(error.message);
      } finally {
        if (!cancelado) setCargandoPensum(false);
      }
    };

    cargarPensum();
    return () => { cancelado = true; };
  }, [activePage, esEstudiante, user]);

  useEffect(() => {
    if (activePage !== 'Mis calificaciones' || !esEstudiante) return;

    let cancelado = false;

    const cargarMisCalificaciones = async () => {
      setCargandoCalificaciones(true);
      setErrorCalificaciones('');

      try {
        const inscripciones = Array.isArray(user.inscripciones)
          ? user.inscripciones
          : [];

        if (inscripciones.length === 0) {
          if (!cancelado) setCalificaciones([]);
          return;
        }

        const resultados = await Promise.all(
          inscripciones.map(async (inscripcion) => {
            const idDetalle = inscripcion.idDetalle ?? inscripcion.id_detalle;
            const idSeccion = inscripcion.idSeccion ?? inscripcion.id_seccion;

            if (idDetalle == null) return [];

            const response = await fetchConError(
              `http://localhost:8082/api/calificaciones/detalle/${idDetalle}`
            );

            if (!response.ok) {
              throw new Error(
                `No se pudieron cargar las calificaciones de la inscripción ${idDetalle} (${response.status}).`
              );
            }

            const data = await response.json();
            const notas = Array.isArray(data) ? data : data.value ?? [];

            return notas.map((nota) => ({
              ...nota,
              idDetalle,
              idSeccion,
            }));
          })
        );

        if (!cancelado) setCalificaciones(resultados.flat());
      } catch (error) {
        if (!cancelado) setErrorCalificaciones(error.message);
      } finally {
        if (!cancelado) setCargandoCalificaciones(false);
      }
    };

    cargarMisCalificaciones();

    return () => {
      cancelado = true;
    };
  }, [activePage, esEstudiante, claveInscripcionesEstudiante]);

  const crearEvaluacion = async (event) => {
    event.preventDefault();
    setGuardandoEvaluacion(true);
    setErrorCalificaciones('');
    setMensajeCalificaciones('');
    try {
      const response = await fetchConError('http://localhost:8082/api/evaluaciones', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          idSeccion: Number(idSeccionCalificaciones),
          nombre: nuevaEvaluacion.nombre.trim(),
          descripcion: nuevaEvaluacion.descripcion.trim(),
          ponderacion: Number(nuevaEvaluacion.ponderacion),
          notaMaxima: Number(nuevaEvaluacion.notaMaxima),
          fechaEvaluacion: nuevaEvaluacion.fechaEvaluacion || null,
        }),
      });
      if (!response.ok) throw new Error((await response.text()) || `No se pudo crear la evaluación (${response.status}).`);
      setNuevaEvaluacion({ nombre: '', descripcion: '', ponderacion: '20', notaMaxima: '100', fechaEvaluacion: '' });
      setMensajeCalificaciones('Evaluación creada correctamente. Ya puedes seleccionarla para registrar notas.');
      const refresh = await fetchConError(`http://localhost:8082/api/evaluaciones/seccion/${idSeccionCalificaciones}`);
      if (refresh.ok) {
        const data = await refresh.json();
        const items = Array.isArray(data) ? data : data.value ?? [];
        setEvaluaciones(items);
        if (items.length) setIdEvaluacionSeleccionada(String(items[items.length - 1].idEvaluacion ?? items[items.length - 1].id_evaluacion));
      }
    } catch (error) {
      setErrorCalificaciones(error.message);
    } finally {
      setGuardandoEvaluacion(false);
    }
  };

  const guardarNota = async (event) => {
    event.preventDefault();
    const evaluacion = evaluaciones.find((item) => String(item.idEvaluacion ?? item.id_evaluacion) === String(idEvaluacionSeleccionada));
    if (!idDetalleSeleccionado || !evaluacion) {
      setErrorCalificaciones('Selecciona una evaluación y un estudiante.');
      return;
    }
    const nota = Number(notaNueva);
    const notaMaxima = Number(evaluacion.notaMaxima ?? evaluacion.nota_maxima ?? 100);
    if (!Number.isFinite(nota) || nota < 0 || nota > notaMaxima) {
      setErrorCalificaciones(`La nota debe estar entre 0 y ${notaMaxima}.`);
      return;
    }
    setGuardandoNotaNueva(true);
    setErrorCalificaciones('');
    setMensajeCalificaciones('');
    try {
      const response = await fetchConError('http://localhost:8082/api/calificaciones', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          idDetalle: Number(idDetalleSeleccionado),
          idEvaluacion: Number(idEvaluacionSeleccionada),
          notaObtenida: nota,
          observaciones: observacionNueva.trim() || null,
        }),
      });
      if (!response.ok) throw new Error((await response.text()) || `No se pudo guardar la calificación (${response.status}).`);
      setMensajeCalificaciones('Calificación registrada correctamente.');
      setNotaNueva('');
      setObservacionNueva('');
      setIdDetalleSeleccionado('');
    } catch (error) {
      setErrorCalificaciones(error.message);
    } finally {
      setGuardandoNotaNueva(false);
    }
  };

  const guardarNotaComponente = async (estudiante, evaluacion, maximoComponente) => {
    const idDetalle = estudiante.idDetalle ?? estudiante.id_detalle;
    const idEvaluacion = evaluacion.idEvaluacion ?? evaluacion.id_evaluacion;
    const clave = `${idDetalle}-${idEvaluacion}`;
    const existente = calificacionesSeccion.find((item) =>
      String(item.idDetalle ?? item.id_detalle) === String(idDetalle) &&
      String(item.idEvaluacion ?? item.id_evaluacion) === String(idEvaluacion) &&
      (item.idCalificacion ?? item.id_calificacion) != null
    );
    const borrador = editandoCalificacion[clave] ?? {};
    const valor = borrador.nota ?? existente?.notaObtenida ?? existente?.nota_obtenida ?? '';
    const nota = Number(valor);
    const maximoEvaluacion = Number(evaluacion.notaMaxima ?? evaluacion.nota_maxima ?? maximoComponente ?? 0);
    const maximo = Math.min(Number(maximoComponente ?? maximoEvaluacion), maximoEvaluacion);
    if (!idDetalle || !idEvaluacion || valor === '' || !Number.isFinite(nota) || nota < 0 || nota > maximo) {
      setErrorCalificaciones(`La nota de ${evaluacion.nombre} debe estar entre 0 y ${maximo}.`);
      return;
    }
    setGuardandoNota(clave);
    setErrorCalificaciones('');
    setMensajeCalificaciones('');
    try {
      await fetchConError(existente
        ? `http://localhost:8082/api/calificaciones/${existente.idCalificacion ?? existente.id_calificacion}`
        : 'http://localhost:8082/api/calificaciones', {
        method: existente ? 'PUT' : 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          idDetalle: Number(idDetalle),
          idEvaluacion: Number(idEvaluacion),
          notaObtenida: nota,
          observaciones: borrador.observaciones ?? existente?.observaciones ?? null,
        }),
      });
      const respuestas = await Promise.all(evaluaciones.map(async (item) => {
        const id = item.idEvaluacion ?? item.id_evaluacion;
        const response = await fetchConError(`http://localhost:8082/api/calificaciones/evaluacion/${id}`);
        const data = await response.json();
        return Array.isArray(data) ? data : data.value ?? [];
      }));
      setCalificacionesSeccion(respuestas.flat());
      setEditandoCalificacion((actual) => { const copia = { ...actual }; delete copia[clave]; return copia; });
      setMensajeCalificaciones(`${evaluacion.nombre}: calificación ${existente ? 'actualizada' : 'registrada'} correctamente.`);
    } catch (error) {
      setErrorCalificaciones(error.message);
    } finally {
      setGuardandoNota(null);
    }
  };

  const eliminarCalificacionFila = async (calificacion) => {
    const id = calificacion.idCalificacion ?? calificacion.id_calificacion;
    if (!id || !window.confirm('¿Deseas eliminar esta calificación?')) return;
    setGuardandoNota(id);
    setErrorCalificaciones('');
    setMensajeCalificaciones('');
    try {
      await fetchConError(`http://localhost:8082/api/calificaciones/${id}`, { method: 'DELETE' });
      const idEvaluacion = calificacion.idEvaluacion ?? calificacion.id_evaluacion;
      if (idEvaluacion != null) {
        const response = await fetchConError(`http://localhost:8082/api/calificaciones/evaluacion/${idEvaluacion}`);
        const data = await response.json();
        setCalificacionesSeccion((actual) => {
          const otras = actual.filter((item) => String(item.idEvaluacion ?? item.id_evaluacion) !== String(idEvaluacion));
          return [...otras, ...(Array.isArray(data) ? data : data.value ?? [])];
        });
      } else {
        setCalificacionesSeccion((actual) => actual.filter((item) => String(item.idCalificacion ?? item.id_calificacion) !== String(id)));
      }
      setMensajeCalificaciones('Calificación eliminada correctamente.');
    } catch (error) {
      setErrorCalificaciones(error.message);
    } finally {
      setGuardandoNota(null);
    }
  };

const statistics = [
  {
    label: 'Estudiantes',
    value: dashboardSummary.estudiantes,
    detail: 'Comunidad estudiantil',
    icon: GraduationCap,
    trend: 'Registrados',
  },
  {
    label: 'Docentes',
    value: dashboardSummary.docentes,
    detail: 'Personal académico',
    icon: Users,
    trend: 'Registrados',
  },
  {
    label: 'Carreras',
    value: dashboardSummary.carreras,
    detail: 'Programas disponibles',
    icon: BookOpen,
    trend: 'Activas',
  },
  {
    label: 'Asignaturas',
    value: dashboardSummary.asignaturas,
    detail: 'Oferta académica',
    icon: ClipboardList,
    trend: 'Activas',
  },
];

  const [sidebarOpen, setSidebarOpen] = useState(false);

  const [students, setStudents] = useState([]);
  const [loadingStudents, setLoadingStudents] = useState(false);
  const [studentsError, setStudentsError] = useState('');
  const [studentSearch, setStudentSearch] = useState('');
  const [showStudentModal, setShowStudentModal] = useState(false);
  const [savingStudent, setSavingStudent] = useState(false);
  const [studentMessage, setStudentMessage] = useState('');
  const [studentFormError, setStudentFormError] = useState('');
  const [editingStudent, setEditingStudent] = useState(null);
  const [studentForm, setStudentForm] = useState({
    nombres: '',
    apellidos: '',
    documentoIdentidad: '',
    fechaNacimiento: '',
    correo: '',
    telefono: '',
    direccion: '',
  });

  // Módulo de Admisiones
  const [admissions, setAdmissions] = useState([]);
  const [loadingAdmissions, setLoadingAdmissions] = useState(false);
  const [admissionsError, setAdmissionsError] = useState('');
  const [admissionSearch, setAdmissionSearch] = useState('');
  const [admissionFilter, setAdmissionFilter] = useState('Todos');
  const [updatingAdmission, setUpdatingAdmission] = useState(null);
  const [admissionMessage, setAdmissionMessage] = useState('');

  const recentActivities = [...admissions]
    .sort(
      (a, b) =>
        new Date(b.fechaSolicitud || 0) - new Date(a.fechaSolicitud || 0)
    )
    .slice(0, 3)
    .map((solicitud) => ({
      id: solicitud.idSolicitud,
      title: `Solicitud de admisión #${solicitud.idSolicitud}`,
      description: `Solicitante #${solicitud.idSolicitante} · Estado: ${solicitud.estado}`,
      time: solicitud.fechaSolicitud
        ? new Date(solicitud.fechaSolicitud).toLocaleDateString('es-DO')
        : 'Fecha no disponible',
      icon: ClipboardList,
    }));

  // Módulo de Docentes
  const [teachers, setTeachers] = useState([]);
  const [loadingTeachers, setLoadingTeachers] = useState(false);
  const [teachersError, setTeachersError] = useState('');
  const [teacherSearch, setTeacherSearch] = useState('');
  const [showTeacherModal, setShowTeacherModal] = useState(false);
  const [savingTeacher, setSavingTeacher] = useState(false);
  const [teacherMessage, setTeacherMessage] = useState('');
  const [teacherFormError, setTeacherFormError] = useState('');
  const [editingTeacher, setEditingTeacher] = useState(null);
  const [teacherForm, setTeacherForm] = useState({
    documentoIdentidad: '',
    nombres: '',
    apellidos: '',
    correo: '',
    telefono: '',
    especialidad: '',
    fechaContratacion: '',
  });

  // Módulo de Secciones
  const [sections, setSections] = useState([]);
  const [loadingSections, setLoadingSections] = useState(false);
  const [sectionsError, setSectionsError] = useState('');
  const [sectionSearch, setSectionSearch] = useState('');
  const [showSectionModal, setShowSectionModal] = useState(false);
  const [savingSection, setSavingSection] = useState(false);
  const [sectionMessage, setSectionMessage] = useState('');
  const [sectionFormError, setSectionFormError] = useState('');
  const [editingSection, setEditingSection] = useState(null);
  const emptySectionForm = {
    idAsignatura: '',
    idPeriodo: '',
    idRecinto: '',
    codigoSeccion: '',
    capacidad: '',
    modalidad: 'Presencial',
  };
  const [sectionForm, setSectionForm] = useState(emptySectionForm);

  // Módulo de Carreras
const [careers, setCareers] = useState([]);
const [loadingCareers, setLoadingCareers] = useState(false);
const [careersError, setCareersError] = useState('');
const [careerSearch, setCareerSearch] = useState('');
const [showCareerModal, setShowCareerModal] = useState(false);
const [savingCareer, setSavingCareer] = useState(false);
const [careerMessage, setCareerMessage] = useState('');
const [careerFormError, setCareerFormError] = useState('');
const [editingCareer, setEditingCareer] = useState(null);

const emptyCareerForm = {
  idEscuela: '',
  codigo: '',
  nombre: '',
  tituloOtorgado: '',
  duracionCuatrimestres: '',
};

const [careerForm, setCareerForm] = useState(emptyCareerForm);

  // Módulo de Recintos
  const [campuses, setCampuses] = useState([]);
  const [loadingCampuses, setLoadingCampuses] = useState(false);
  const [campusesError, setCampusesError] = useState('');
  const [campusSearch, setCampusSearch] = useState('');
  const [showCampusModal, setShowCampusModal] = useState(false);
  const [savingCampus, setSavingCampus] = useState(false);
  const [campusMessage, setCampusMessage] = useState('');
  const [campusFormError, setCampusFormError] = useState('');
  const [editingCampus, setEditingCampus] = useState(null);
  const emptyCampusForm = {
    nombre: '',
    direccion: '',
    ciudad: '',
    latitud: '',
    longitud: '',
    telefono: '',
  };
  const [campusForm, setCampusForm] = useState(emptyCampusForm);


  // Funciones del módulo de Carreras
  const handleCareerChange = (e) => {
    const { name, value } = e.target;
    setCareerForm((previous) => ({ ...previous, [name]: value }));
  };

  const openEditCareer = (career) => {
    setEditingCareer(career);
    setCareerForm({
      idEscuela: career.idEscuela ?? career.id_escuela ?? '',
      codigo: career.codigo ?? '',
      nombre: career.nombre ?? '',
      tituloOtorgado: career.tituloOtorgado ?? career.titulo_otorgado ?? '',
      duracionCuatrimestres: career.duracionCuatrimestres ?? career.duracion_cuatrimestres ?? '',
    });
    setCareerMessage('');
    setCareerFormError('');
    setShowCareerModal(true);
  };

  const loadCareers = async () => {
    setLoadingCareers(true);
    setCareersError('');
    try {
      const response = await fetchConError('http://localhost:8082/api/carreras');
      const data = await response.json();
      setCareers(Array.isArray(data) ? data : data.value ?? []);
    } catch (error) {
      setCareersError(error.message);
    } finally {
      setLoadingCareers(false);
    }
  };

  const handleCareerStatus = async (career) => {
    const id = career.idCarrera ?? career.id_carrera;
    const nuevoEstado = String(career.estado ?? '').toLowerCase() === 'activa' ? 'Inactiva' : 'Activa';
    setCareersError('');
    try {
      const params = new URLSearchParams({ estado: nuevoEstado });
      await fetchConError(`http://localhost:8082/api/carreras/${id}/estado?${params.toString()}`, {
        method: 'PATCH',
      });
      setCareers((previous) => previous.map((item) =>
        (item.idCarrera ?? item.id_carrera) === id ? { ...item, estado: nuevoEstado } : item
      ));
      setCareerMessage(`Estado de ${career.nombre} actualizado a ${nuevoEstado}.`);
    } catch (error) {
      setCareersError(error.message);
    }
  };

  const handleCareerSubmit = async (e) => {
    e.preventDefault();
    setSavingCareer(true);
    setCareerFormError('');
    setCareerMessage('');
    const isEditing = editingCareer !== null;
    try {
      const payload = {
        idEscuela: Number(careerForm.idEscuela),
        codigo: careerForm.codigo.trim(),
        nombre: careerForm.nombre.trim(),
        tituloOtorgado: careerForm.tituloOtorgado.trim(),
        duracionCuatrimestres: Number(careerForm.duracionCuatrimestres),
        estado: editingCareer?.estado ?? 'Activa',
      };
      if (!payload.idEscuela || !payload.codigo || !payload.nombre || !payload.tituloOtorgado ||
          !Number.isInteger(payload.duracionCuatrimestres) || payload.duracionCuatrimestres < 1) {
        throw new Error('Completa todos los campos con valores válidos.');
      }
      const id = editingCareer?.idCarrera ?? editingCareer?.id_carrera;
      await fetchConError(
        isEditing ? `http://localhost:8082/api/carreras/${id}` : 'http://localhost:8082/api/carreras',
        {
          method: isEditing ? 'PUT' : 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify(payload),
        }
      );
      await loadCareers();
      setCareerMessage(isEditing ? 'Carrera actualizada correctamente.' : 'Carrera registrada correctamente.');
      window.setTimeout(() => {
        setShowCareerModal(false);
        setEditingCareer(null);
        setCareerForm(emptyCareerForm);
        setCareerMessage('');
      }, 800);
    } catch (error) {
      setCareerFormError(error.message);
    } finally {
      setSavingCareer(false);
    }
  };

  const handleCampusChange = (e) => {
    const { name, value } = e.target;
    setCampusForm((previous) => ({ ...previous, [name]: value }));
  };

  const openEditCampus = (campus) => {
    setEditingCampus(campus);
    setCampusForm({
      nombre: campus.nombre ?? '',
      direccion: campus.direccion ?? '',
      ciudad: campus.ciudad ?? '',
      latitud: campus.latitud ?? '',
      longitud: campus.longitud ?? '',
      telefono: campus.telefono ?? '',
    });
    setCampusMessage('');
    setCampusFormError('');
    setShowCampusModal(true);
  };

  const loadCampuses = async () => {
    setLoadingCampuses(true);
    setCampusesError('');
    try {
      const response = await fetchConError('http://localhost:8084/api/recintos');
      if (!response.ok) throw new Error(`Error del servidor: ${response.status}`);
      const data = await response.json();
      setCampuses(Array.isArray(data) ? data : data.value ?? []);
    } catch (error) {
      setCampusesError(error.message);
    } finally {
      setLoadingCampuses(false);
    }
  };

  const handleCampusStatus = async (campus) => {
    const nuevoEstado = campus.estado === 'Activo' ? 'Inactivo' : 'Activo';
    try {
      const response = await fetchConError(
        `http://localhost:8084/api/recintos/${campus.idRecinto}/estado?estado=${nuevoEstado}`,
        { method: 'PATCH' }
      );
      if (!response.ok) {
        const errorText = await response.text();
        throw new Error(errorText || `No se pudo actualizar el estado (${response.status}).`);
      }
      setCampuses((previous) =>
        previous.map((item) =>
          item.idRecinto === campus.idRecinto ? { ...item, estado: nuevoEstado } : item
        )
      );
      setCampusMessage(`Estado del recinto ${campus.nombre} actualizado a ${nuevoEstado}.`);
    } catch (error) {
      setCampusesError(error.message);
    }
  };

  const handleCampusSubmit = async (e) => {
    e.preventDefault();
    setSavingCampus(true);
    setCampusFormError('');
    setCampusMessage('');
    const isEditing = editingCampus !== null;

    const optionalDecimal = (value) => value.trim() === '' ? null : Number(value);
    const payload = {
      nombre: campusForm.nombre.trim(),
      direccion: campusForm.direccion.trim(),
      ciudad: campusForm.ciudad.trim(),
      latitud: optionalDecimal(campusForm.latitud),
      longitud: optionalDecimal(campusForm.longitud),
      telefono: campusForm.telefono.trim() || null,
      estado: editingCampus?.estado ?? 'Activo',
    };

    try {
      if ((payload.latitud === null) !== (payload.longitud === null)) {
        throw new Error('Debes indicar ambas coordenadas o dejar las dos vacías.');
      }
      if (payload.latitud !== null && (payload.latitud < -90 || payload.latitud > 90)) {
        throw new Error('La latitud debe estar entre -90 y 90.');
      }
      if (payload.longitud !== null && (payload.longitud < -180 || payload.longitud > 180)) {
        throw new Error('La longitud debe estar entre -180 y 180.');
      }

      const url = isEditing
        ? `http://localhost:8084/api/recintos/${editingCampus.idRecinto}`
        : 'http://localhost:8084/api/recintos';
      const response = await fetchConError(url, {
        method: isEditing ? 'PUT' : 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload),
      });

      if (!response.ok) {
        const errorText = await response.text();
        throw new Error(errorText || `Error ${response.status}`);
      }

      await loadCampuses();
      setCampusMessage(isEditing
        ? 'Recinto actualizado correctamente.'
        : 'Recinto registrado correctamente.');
      window.setTimeout(() => {
        setShowCampusModal(false);
        setEditingCampus(null);
        setCampusForm(emptyCampusForm);
        setCampusMessage('');
      }, 800);
    } catch (error) {
      setCampusFormError(error.message);
    } finally {
      setSavingCampus(false);
    }
  };

  const handleSectionChange = (e) => {
    const { name, value } = e.target;
    setSectionForm((previous) => ({ ...previous, [name]: value }));
  };

  const openEditSection = (section) => {
    setEditingSection(section);
    setSectionForm({
      idAsignatura: section.idAsignatura ?? '',
      idPeriodo: section.idPeriodo ?? '',
      idRecinto: section.idRecinto ?? '',
      codigoSeccion: section.codigoSeccion ?? '',
      capacidad: section.capacidad ?? '',
      modalidad: section.modalidad ?? 'Presencial',
    });
    setSectionMessage('');
    setSectionFormError('');
    setShowSectionModal(true);
  };

  const handleSectionStatus = async (section) => {
    const nuevoEstado = section.estado === 'Activo' ? 'Inactivo' : 'Activo';
    try {
      const response = await fetchConError(
        `http://localhost:8084/api/secciones/${section.idSeccion}/estado?estado=${nuevoEstado}`,
        { method: 'PATCH' }
      );
      if (!response.ok) {
        const errorText = await response.text();
        throw new Error(errorText || `No se pudo actualizar el estado (${response.status}).`);
      }
      setSections((previous) =>
        previous.map((item) =>
          item.idSeccion === section.idSeccion ? { ...item, estado: nuevoEstado } : item
        )
      );
      setSectionMessage(`Estado de la sección ${section.codigoSeccion} actualizado.`);
    } catch (error) {
      setSectionsError(error.message);
    }
  };

  const handleSectionSubmit = async (e) => {
    e.preventDefault();
    setSavingSection(true);
    setSectionFormError('');
    setSectionMessage('');
    const isEditing = editingSection !== null;

    try {
      const payload = {
        idAsignatura: Number(sectionForm.idAsignatura),
        idPeriodo: Number(sectionForm.idPeriodo),
        idRecinto: Number(sectionForm.idRecinto),
        codigoSeccion: sectionForm.codigoSeccion.trim(),
        capacidad: Number(sectionForm.capacidad),
        modalidad: sectionForm.modalidad,
        estado: editingSection?.estado ?? 'Activo',
      };
      const url = isEditing
        ? `http://localhost:8084/api/secciones/${editingSection.idSeccion}`
        : 'http://localhost:8084/api/secciones';

      const response = await fetchConError(url, {
        method: isEditing ? 'PUT' : 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload),
      });

      if (!response.ok) {
        const errorText = await response.text();
        throw new Error(errorText || `Error ${response.status}`);
      }

      const updatedResponse = await fetchConError('http://localhost:8084/api/secciones');
      if (!updatedResponse.ok) {
        throw new Error('La operación se completó, pero no se pudo actualizar el directorio.');
      }
      const updatedData = await updatedResponse.json();
      setSections(Array.isArray(updatedData) ? updatedData : updatedData.value ?? []);
      setSectionMessage(
        isEditing ? 'Sección actualizada correctamente.' : 'Sección registrada correctamente.'
      );

      window.setTimeout(() => {
        setShowSectionModal(false);
        setSectionMessage('');
        setEditingSection(null);
        setSectionForm(emptySectionForm);
      }, 800);
    } catch (error) {
      setSectionFormError(error.message);
    } finally {
      setSavingSection(false);
    }
  };

  const handleTeacherChange = (e) => {
    const { name, value } = e.target;
    setTeacherForm((previous) => ({ ...previous, [name]: value }));
  };

  const openEditTeacher = (teacher) => {
    setEditingTeacher(teacher);
    setTeacherForm({
      documentoIdentidad: teacher.documentoIdentidad ?? '',
      nombres: teacher.nombres ?? '',
      apellidos: teacher.apellidos ?? '',
      correo: teacher.correo ?? '',
      telefono: teacher.telefono ?? '',
      especialidad: teacher.especialidad ?? '',
      fechaContratacion: teacher.fechaContratacion ?? '',
    });
    setTeacherMessage('');
    setTeacherFormError('');
    setShowTeacherModal(true);
  };

  const handleTeacherStatus = async (teacher) => {
    const nuevoEstado = teacher.estado === 'Activo' ? 'Inactivo' : 'Activo';
    try {
      const response = await fetchConError(
        `http://localhost:8083/api/docentes/${teacher.idDocente}/estado?estado=${nuevoEstado}`,
        { method: 'PATCH' }
      );
      if (!response.ok) {
        const errorText = await response.text();
        throw new Error(errorText || `No se pudo actualizar el estado (${response.status}).`);
      }
      setTeachers((previous) =>
        previous.map((item) =>
          item.idDocente === teacher.idDocente ? { ...item, estado: nuevoEstado } : item
        )
      );
    } catch (error) {
      setTeachersError(error.message);
    }
  };

  const handleTeacherSubmit = async (e) => {
    e.preventDefault();
    setSavingTeacher(true);
    setTeacherFormError('');
    setTeacherMessage('');
    const isEditing = editingTeacher !== null;

    try {
      const payload = {
        ...teacherForm,
        fechaContratacion: teacherForm.fechaContratacion || null,
        estado: editingTeacher?.estado ?? 'Activo',
      };
      const url = isEditing
        ? `http://localhost:8083/api/docentes/${editingTeacher.idDocente}`
        : 'http://localhost:8083/api/docentes';

      const response = await fetchConError(url, {
        method: isEditing ? 'PUT' : 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload),
      });

      if (!response.ok) {
        const errorText = await response.text();
        throw new Error(errorText || `Error ${response.status}`);
      }

      setTeacherMessage(
        isEditing ? 'Docente actualizado correctamente.' : 'Docente registrado correctamente.'
      );

      const updatedResponse = await fetchConError('http://localhost:8083/api/docentes');
      if (!updatedResponse.ok) {
        throw new Error('La operación se completó, pero no se pudo actualizar el directorio.');
      }
      const updatedData = await updatedResponse.json();
      setTeachers(Array.isArray(updatedData) ? updatedData : updatedData.value ?? []);

      window.setTimeout(() => {
        setShowTeacherModal(false);
        setTeacherMessage('');
        setEditingTeacher(null);
        setTeacherForm({
          documentoIdentidad: '',
          nombres: '',
          apellidos: '',
          correo: '',
          telefono: '',
          especialidad: '',
          fechaContratacion: '',
        });
      }, 800);
    } catch (error) {
      setTeacherFormError(error.message);
    } finally {
      setSavingTeacher(false);
    }
  };

  const handleStudentChange = (e) => {
    const { name, value } = e.target;

    setStudentForm((previous) => ({
      ...previous,
      [name]: value,
    }));
  };

  const openEditStudent = (student) => {
    setEditingStudent(student);

    setStudentForm({
      nombres: student.nombres ?? '',
      apellidos: student.apellidos ?? '',
      documentoIdentidad: student.documentoIdentidad ?? '',
      fechaNacimiento: student.fechaNacimiento ?? '',
      correo: student.correo ?? '',
      telefono: student.telefono ?? '',
      direccion: student.direccion ?? '',
    });

    setStudentMessage('');
    setStudentFormError('');
    setShowStudentModal(true);
  };

  const handleStudentStatus = async (student) => {
    const nuevoEstado =
      student.estado === 'Activo' ? 'Inactivo' : 'Activo';

    try {
      const response = await fetchConError(
        `http://localhost:8081/api/solicitantes/${student.idSolicitante}/estado?estado=${nuevoEstado}`,
        {
          method: 'PATCH',
        }
      );

      if (!response.ok) {
        throw new Error('No se pudo actualizar el estado del estudiante.');
      }

      setStudents((previous) =>
        previous.map((item) =>
          item.idSolicitante === student.idSolicitante
            ? { ...item, estado: nuevoEstado }
            : item
        )
      );
    } catch (error) {
      alert(error.message);
    }
  };

  const handleStudentSubmit = async (e) => {
    e.preventDefault();

    setSavingStudent(true);
    setStudentFormError('');
    setStudentMessage('');

    const isEditing = editingStudent !== null;

    try {
      const payload = {
        ...studentForm,
        fechaNacimiento: studentForm.fechaNacimiento || null,
        estado: editingStudent?.estado ?? 'Activo',
      };

      const url = isEditing
        ? `http://localhost:8081/api/solicitantes/${editingStudent.idSolicitante}`
        : 'http://localhost:8081/api/solicitantes';

      const response = await fetchConError(url, {
        method: isEditing ? 'PUT' : 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(payload),
      });

      if (!response.ok) {
        const errorText = await response.text();
        throw new Error(errorText || `Error ${response.status}`);
      }

      setStudentMessage(
        isEditing
          ? 'Estudiante actualizado correctamente.'
          : 'Estudiante registrado correctamente.'
      );

      const updatedResponse = await fetchConError(
        'http://localhost:8081/api/solicitantes'
      );

      if (!updatedResponse.ok) {
        throw new Error(
          'La operación se completó, pero no se pudo actualizar el directorio.'
        );
      }

      const updatedData = await updatedResponse.json();

      setStudents(
        Array.isArray(updatedData)
          ? updatedData
          : updatedData.value ?? []
      );

      setTimeout(() => {
        setShowStudentModal(false);
        setStudentMessage('');
        setEditingStudent(null);
        setStudentForm({
          nombres: '',
          apellidos: '',
          documentoIdentidad: '',
          fechaNacimiento: '',
          correo: '',
          telefono: '',
          direccion: '',
        });
      }, 1000);
    } catch (error) {
      setStudentFormError(error.message);
    } finally {
      setSavingStudent(false);
    }
  };

  useEffect(() => {
    if (activePage !== 'Estudiantes') return;

    const fetchStudents = async () => {
      setLoadingStudents(true);
      setStudentsError('');

      try {
        const response = await fetchConError(
          'http://localhost:8081/api/solicitantes'
        );

        if (!response.ok) {
          throw new Error(`Error del servidor: ${response.status}`);
        }

        const data = await response.json();

        const records = Array.isArray(data)
          ? data
          : data.value ?? [];

        setStudents(records);
      } catch (error) {
        setStudentsError(error.message);
      } finally {
        setLoadingStudents(false);
      }
    };

    fetchStudents();
  }, [activePage]);

  const handleAdmissionStatus = async (solicitud, nuevoEstado) => {
    if (!['Pendiente', 'Aprobada', 'Rechazada'].includes(nuevoEstado)) return;

    // El procedimiento actualiza también las observaciones. Conservamos el texto
    // existente si el usuario no desea modificarlo.
    const observaciones = window.prompt(
      'Observaciones de la solicitud (puedes conservar o modificar el texto):',
      solicitud.observaciones ?? ''
    );

    if (observaciones === null) return;

    setUpdatingAdmission(solicitud.idSolicitud);
    setAdmissionMessage('');
    setAdmissionsError('');

    try {
      const params = new URLSearchParams({
        estado: nuevoEstado,
        observaciones,
      });

      const response = await fetchConError(
        `http://localhost:8081/api/solicitudes-admision/${solicitud.idSolicitud}/estado?${params.toString()}`,
        { method: 'PUT' }
      );

      if (!response.ok) {
        const errorText = await response.text();
        throw new Error(errorText || `No se pudo actualizar la solicitud (${response.status}).`);
      }

      setAdmissions((previous) =>
        previous.map((item) =>
          item.idSolicitud === solicitud.idSolicitud
            ? { ...item, estado: nuevoEstado, observaciones }
            : item
        )
      );
      setAdmissionMessage(`Solicitud #${solicitud.idSolicitud} actualizada correctamente.`);
    } catch (error) {
      setAdmissionsError(error.message);
    } finally {
      setUpdatingAdmission(null);
    }
  };
useEffect(() => {
  if (activePage !== 'Admisiones' && activePage !== 'Dashboard') return;

    const fetchAdmissions = async () => {
      setLoadingAdmissions(true);
      setAdmissionsError('');

      try {
        const response = await fetchConError('http://localhost:8081/api/solicitudes-admision');

        if (!response.ok) {
          throw new Error(`Error del servidor: ${response.status}`);
        }

        const data = await response.json();
        setAdmissions(Array.isArray(data) ? data : data.value ?? []);
      } catch (error) {
        setAdmissionsError(error.message);
      } finally {
        setLoadingAdmissions(false);
      }
    };

    fetchAdmissions();
  }, [activePage]);

  useEffect(() => {
    if (activePage !== 'Docentes') return;

    const fetchTeachers = async () => {
      setLoadingTeachers(true);
      setTeachersError('');
      try {
        const response = await fetchConError('http://localhost:8083/api/docentes');
        if (!response.ok) {
          throw new Error(`Error del servidor: ${response.status}`);
        }
        const data = await response.json();
        setTeachers(Array.isArray(data) ? data : data.value ?? []);
      } catch (error) {
        setTeachersError(error.message);
      } finally {
        setLoadingTeachers(false);
      }
    };

    fetchTeachers();
  }, [activePage]);

  useEffect(() => {
    if (activePage !== 'Horarios') return;

    const fetchSections = async () => {
      setLoadingSections(true);
      setSectionsError('');
      try {
        const response = await fetchConError('http://localhost:8084/api/secciones');
        if (!response.ok) {
          throw new Error(`Error del servidor: ${response.status}`);
        }
        const data = await response.json();
        setSections(Array.isArray(data) ? data : data.value ?? []);
      } catch (error) {
        setSectionsError(error.message);
      } finally {
        setLoadingSections(false);
      }
    };

    fetchSections();
  }, [activePage]);

  useEffect(() => {
    if (activePage === 'Carreras') {
      loadCareers();
    }
  }, [activePage]);

  useEffect(() => {
    if (activePage === 'Recintos') {
      loadCampuses();
    }
  }, [activePage]);

  const filteredCareers = careers.filter((career) => {
    const search = careerSearch.toLowerCase();
    return [
      career.idCarrera ?? career.id_carrera,
      career.codigo,
      career.nombre,
      career.tituloOtorgado ?? career.titulo_otorgado,
      career.duracionCuatrimestres ?? career.duracion_cuatrimestres,
      career.estado,
    ].some((value) => String(value ?? '').toLowerCase().includes(search));
  });

  const filteredCampuses = campuses.filter((campus) => {
    const search = campusSearch.toLowerCase();
    return [
      campus.idRecinto,
      campus.nombre,
      campus.direccion,
      campus.ciudad,
      campus.telefono,
      campus.estado,
    ].some((value) => String(value ?? '').toLowerCase().includes(search));
  });

  const filteredSections = sections.filter((section) => {
    const search = sectionSearch.toLowerCase();
    return [
      section.idSeccion,
      section.idAsignatura,
      section.idPeriodo,
      section.idRecinto,
      section.codigoSeccion,
      section.capacidad,
      section.modalidad,
      section.estado,
    ].some((value) => String(value ?? '').toLowerCase().includes(search));
  });

  const filteredTeachers = teachers.filter((teacher) => {
    const search = teacherSearch.toLowerCase();
    return [
      teacher.idDocente,
      teacher.nombres,
      teacher.apellidos,
      teacher.documentoIdentidad,
      teacher.correo,
      teacher.especialidad,
      teacher.estado,
    ].some((value) => String(value ?? '').toLowerCase().includes(search));
  });

  const filteredAdmissions = admissions.filter((solicitud) => {
    const search = admissionSearch.toLowerCase();
    const matchesSearch = [
      solicitud.idSolicitud,
      solicitud.idSolicitante,
      solicitud.idCarrera,
      solicitud.idRecinto,
      solicitud.estado,
      solicitud.observaciones,
    ].some((value) => String(value ?? '').toLowerCase().includes(search));

    const matchesStatus =
      admissionFilter === 'Todos' || solicitud.estado === admissionFilter;

    return matchesSearch && matchesStatus;
  });

  const filteredStudents = students.filter((student) => {
    const search = studentSearch.toLowerCase();

    return [
      student.nombres,
      student.apellidos,
      student.documentoIdentidad,
      student.correo,
    ].some((value) => (value ?? '').toLowerCase().includes(search));
  });

  const moduleDescriptions = {
    Estudiantes: 'Administra los expedientes y la información de los estudiantes.',
    Admisiones: 'Gestiona las solicitudes y los procesos de admisión.',
    Carreras: 'Consulta y administra la oferta académica de NOVA.',
    Docentes: 'Administra la información del personal docente.',
    Horarios: 'Organiza los horarios, asignaturas y secciones.',
    Recintos: 'Consulta y administra los recintos universitarios.',
  };

  return (
    <div className="app-shell">
      {sidebarOpen && (
        <button
          className="mobile-overlay"
          onClick={() => setSidebarOpen(false)}
          aria-label="Cerrar menú"
        />
      )}

      <aside className={`sidebar ${sidebarOpen ? 'sidebar-open' : ''}`}>
        <div className="brand">
          <div className="brand-symbol">N</div>
          <div className="brand-copy">
            <strong>NOVA</strong>
            <span>UNIVERSITY SYSTEM</span>
          </div>
          <button
            className="close-sidebar"
            onClick={() => setSidebarOpen(false)}
          >
            <X size={19} />
          </button>
        </div>

        <div className="sidebar-caption">WORKSPACE</div>

        <nav className="nav-list">
          {navegacionVisible.map((item) => {
            const Icon = item.icon;
            const selected = activePage === item.label;

            return (
              <button
                key={item.label}
                className={`nav-link ${selected ? 'selected' : ''}`}
                onClick={() => {
                  setActivePage(item.label);
                  setSidebarOpen(false);
                }}
              >
                <Icon size={19} strokeWidth={1.8} />
                <span>{item.label}</span>
                {selected && <span className="active-dot" />}
              </button>
            );
          })}
        </nav>

        <div className="sidebar-spacer" />

        <div className="sidebar-ai">
          <div className="ai-mini-icon">
            <Sparkles size={19} />
          </div>
          <div className="ai-mini-copy">
            <strong>NOVA AI</strong>
            <span>Tu asistente institucional</span>
          </div>
          <ArrowUpRight size={16} />
        </div>

        <button className="sidebar-settings">
          <Settings size={18} />
          <span>Configuración</span>
        </button>

       <div className="sidebar-profile">
  <div className="profile-avatar">
    {(user.nombre_usuario || 'AD').substring(0, 2).toUpperCase()}
  </div>
  <div className="profile-info">
    <strong>{user.nombre_usuario}</strong>
    <span>{user.rol}</span>
  </div>
  <button
    type="button"
    className="logout-button"
    onClick={onLogout}
    title="Cerrar sesión"
  >
    Salir
  </button>
</div>
      </aside>

      <main className="main-area">
        <header className="topbar">
          <button
            className="mobile-menu"
            onClick={() => setSidebarOpen(true)}
            aria-label="Abrir menú"
          >
            <Menu size={21} />
          </button>

          <div className="topbar-context">
            <span>Universidad NOVA</span>
            <span className="context-divider">/</span>
            <strong>{activePage}</strong>
          </div>

          <div className="topbar-right">
            <label className="search-field">
              <Search size={17} />
              <input placeholder="Buscar..." />
              <kbd><Command size={11} /> K</kbd>
            </label>

            <button className="notification-button" aria-label="Notificaciones">
              <Bell size={19} />
              <i />
            </button>

            <div className="top-profile">
              <div className="profile-avatar small">{(user.nombre_usuario || "NV").substring(0, 2).toUpperCase()}</div>
              <ChevronDown size={15} />
            </div>
          </div>
        </header>

        <div className="page-content">
          {activePage === 'Dashboard' ? (
            esAdministrador ? (
            <>
              <section className="hero-section">
                <div className="hero-copy">
                  <div className="welcome-tag">
                    <span className="welcome-indicator" />
                    PANEL INSTITUCIONAL
                  </div>

                  <h1>
                    Un nuevo día para<br />
                    <span>hacer grandes cosas.</span>
                  </h1>

                  <p>
                    Toda la actividad académica de NOVA,
                    organizada en un solo espacio.
                  </p>

                  <div className="hero-meta">
                    <span><CalendarDays size={15} /> Período académico 2026</span>
                    <span className="meta-divider" />
                    <span><MapPin size={15} /> Santo Domingo · Santiago</span>
                  </div>
                </div>

                <div className="hero-art">
                  <div className="hero-circle circle-one" />
                  <div className="hero-circle circle-two" />
                  <div className="hero-art-content">
                    <span>UNIVERSIDAD</span>
                    <strong>NOVA</strong>
                    <div className="hero-art-line" />
                    <small>KNOWLEDGE · INNOVATION · FUTURE</small>
                  </div>
                  <div className="hero-art-number">01 / 26</div>
                </div>
              </section>

              <section className="stats-section">
                <div className="section-title">
                  <div>
                    <span className="section-kicker">EN CIFRAS</span>
                    <h2>Resumen general</h2>
                  </div>
                  <button className="text-action">
                    Ver reportes <ArrowRight size={15} />
                  </button>
                </div>

                <div className="stats-grid">
                  {dashboardError && (
  <p className="students-error">{dashboardError}</p>
)}

{loadingDashboard && (
  <p>Cargando estadísticas institucionales...</p>
)}
                  {statistics.map((stat, index) => {
                    const Icon = stat.icon;

                    return (
                      <article
                        className={`stat-card stat-card-${index + 1}`}
                        key={stat.label}
                      >
                        <div className="stat-card-top">
                          <div className="stat-icon">
                            <Icon size={20} strokeWidth={1.7} />
                          </div>
                          <span className="stat-trend">{stat.trend}</span>
                        </div>

<div className="stat-number">
  {loadingDashboard
    ? '...'
    : Number(stat.value).toLocaleString('es-DO')}
</div>                        <div className="stat-label">{stat.label}</div>
                        <div className="stat-detail">{stat.detail}</div>
                      </article>
                    );
                  })}
                </div>
              </section>

              <section className="lower-grid">
                <div className="activity-panel">
                  <div className="section-title activity-heading">
                    <div>
                      <span className="section-kicker">LO QUE SUCEDE</span>
                      <h2>Actividad reciente</h2>
                    </div>
                    <button className="icon-more" aria-label="Más opciones">
                      <MoreHorizontal size={21} />
                    </button>
                  </div>

                  <div className="activity-list">
                    {recentActivities.length === 0 && (
  <div className="students-message">
    No hay solicitudes de admisión registradas todavía.
  </div>
)}
                    {recentActivities.map((activity) => {
                        const Icon = activity.icon;

                      return (
                 <div className="activity-item" key={activity.id}>                  
               <div className="activity-icon">
                            <Icon size={18} />
                          </div>

                          <div className="activity-copy">
                            <strong>{activity.title}</strong>
                            <p>{activity.description}</p>
                            <span><Clock3 size={12} /> {activity.time}</span>
                          </div>

                          <ArrowUpRight className="activity-arrow" size={17} />
                        </div>
                      );
                    })}
                  </div>

                  <button className="activity-footer">
                    Consultar actividad <ArrowRight size={15} />
                  </button>
                </div>

                <div className="ai-panel">
                  <div className="ai-panel-top">
                    <div className="ai-emblem">
                      <Sparkles size={23} />
                    </div>
                    <span className="ai-status">
                      <i /> DISPONIBLE
                    </span>
                  </div>

                  <div className="ai-panel-copy">
                    <span className="section-kicker">INTELIGENCIA INSTITUCIONAL</span>
                    <h2>Conoce NOVA AI.</h2>
                    <p>
                      Consulta información académica, procesos,
                      registros y datos institucionales mediante
                      nuestro asistente inteligente.
                    </p>
                  </div>

                  <div className="ai-suggestion">
                    <CircleHelp size={16} />
                    <span>¿Qué información necesitas hoy?</span>
                  </div>

                 <Chatbot textoBoton="Abrir asistente" />

                  <div className="ai-decoration">N</div>
                </div>
              </section>

              <footer className="page-footer">
                <span>© 2026 Universidad NOVA</span>
                <span>INNOVATION THROUGH KNOWLEDGE</span>
              </footer>
            </>
            ) : (
              <>
                <section className="hero-section">
                  <div className="hero-copy">
                    <div className="welcome-tag"><span className="welcome-indicator" /> PORTAL ACADÉMICO</div>
                    <h1>¡Bienvenido/a,<br /><span>{nombreVisible}.</span></h1>
                    <p>{esEstudiante ? 'Tu espacio para consultar tu vida académica en Universidad NOVA.' : 'Tu espacio de trabajo para gestionar tu actividad docente en Universidad NOVA.'}</p>
                    <div className="hero-meta"><span><CalendarDays size={15} /> Período académico 2026</span><span className="meta-divider" /><span><MapPin size={15} /> Santo Domingo · Santiago</span></div>
                  </div>
                  <div className="hero-art"><div className="hero-circle circle-one" /><div className="hero-circle circle-two" /><div className="hero-art-content"><span>UNIVERSIDAD</span><strong>NOVA</strong><div className="hero-art-line" /><small>KNOWLEDGE · INNOVATION · FUTURE</small></div><div className="hero-art-number">01 / 26</div></div>
                </section>
                <section className="stats-section">
                  <div className="section-title"><div><span className="section-kicker">MI ESPACIO</span><h2>{esEstudiante ? 'Mi vida académica' : 'Mi actividad docente'}</h2></div></div>
                  <div className="stats-grid">
                    {(esEstudiante ? [
                      { label: 'Mi carrera', detail: 'Programa académico asignado', icon: GraduationCap },
                      { label: 'Mis asignaturas', detail: 'Asignaturas inscritas', icon: BookOpen },
                      { label: 'Mi horario', detail: 'Clases de la semana', icon: CalendarDays },
                      { label: 'Mis calificaciones', detail: 'Resultados publicados', icon: ClipboardList },
                    ] : [
                      { label: 'Mis secciones', detail: 'Secciones asignadas', icon: BookOpen },
                      { label: 'Mis estudiantes', detail: 'Estudiantes inscritos', icon: GraduationCap },
                      { label: 'Mi horario', detail: 'Clases de la semana', icon: CalendarDays },
                      { label: 'Calificaciones', detail: 'Gestión de evaluaciones', icon: ClipboardList },
                    ]).map((item, index) => { const Icon = item.icon; return <article role="button" tabIndex={0} onClick={() => setActivePage(item.label)} onKeyDown={(event) => event.key === 'Enter' && setActivePage(item.label)} className={`stat-card stat-card-${index + 1}`} key={item.label} style={{ cursor: 'pointer' }}><div className="stat-card-top"><div className="stat-icon"><Icon size={20} strokeWidth={1.7} /></div><ArrowUpRight size={16} /></div><div className="stat-label">{item.label}</div><div className="stat-detail">{item.detail}</div></article>; })}
                  </div>
                </section>
                <section className="lower-grid">
                  <div className="activity-panel"><div className="section-title activity-heading"><div><span className="section-kicker">UNIVERSIDAD NOVA</span><h2>Actividad reciente</h2></div></div><div className="activity-list"><div className="activity-item"><div className="activity-icon"><CalendarDays size={18} /></div><div className="activity-copy"><strong>Tu portal académico está listo</strong><p>{esEstudiante ? 'Aquí podrás consultar tus asignaturas, horario y calificaciones.' : 'Aquí podrás consultar tus secciones, horario y gestionar calificaciones.'}</p><span><Clock3 size={12} /> Información institucional</span></div></div></div></div>
                  <div className="ai-panel"><div className="ai-panel-top"><div className="ai-emblem"><Sparkles size={23} /></div><span className="ai-status"><i /> DISPONIBLE</span></div><div className="ai-panel-copy"><span className="section-kicker">INTELIGENCIA INSTITUCIONAL</span><h2>Conoce NOVA AI.</h2><p>Consulta información académica, procesos, registros y datos institucionales mediante nuestro asistente inteligente.</p></div><div className="ai-suggestion"><CircleHelp size={16} /><span>¿Qué información necesitas hoy?</span></div><Chatbot textoBoton="Abrir asistente" /><div className="ai-decoration">N</div></div>
                </section>
                <footer className="page-footer"><span>© 2026 Universidad NOVA</span><span>INNOVATION THROUGH KNOWLEDGE</span></footer>
              </>
            )
          ) : !esAdministrador ? (
            <section className="module-page">
              <div className="module-heading">
                <span className="section-kicker">PORTAL ACADÉMICO</span>
                <h1>{activePage}</h1>
                <p>{esEstudiante ? 'Consulta tu información académica personal.' : 'Consulta y administra tu actividad docente.'}</p>
              </div>
              {(activePage === 'Calificaciones' && !esEstudiante) || (activePage === 'Mis calificaciones' && esEstudiante) ? (
                <div className="module-panel">
                  <div className="module-panel-heading"><div><span className="section-kicker">GESTIÓN ACADÉMICA</span><h2>{esEstudiante ? 'Mis calificaciones' : 'Evaluaciones y calificaciones'}</h2><p>{esEstudiante ? 'Consulta los resultados registrados en tu expediente.' : 'Consulta evaluaciones de tus secciones y actualiza las notas de tus estudiantes.'}</p></div></div>
                  {esEstudiante ? (
                    inscripcionesEstudiante.length === 0 ? (
                      <p className="students-message">Tu sesión no incluye el identificador de detalle de inscripción. Necesitamos incorporarlo a la respuesta del inicio de sesión para mostrar tus notas.</p>
                    ) : cargandoCalificaciones ? (
                      <p className="students-message">Cargando tus calificaciones...</p>
                    ) : errorCalificaciones ? (
                      <p className="students-message">{errorCalificaciones}</p>
                    ) : calificaciones.length === 0 ? (
                      <p className="students-message">Todavía no tienes calificaciones registradas.</p>
                    ) : (
                      <div className="table-responsive student-grades-table-wrap">
                        <table className="data-table student-grades-table">
                          <thead>
                            <tr>
                              <th>Código</th>
                              <th>Asignatura</th>
                              <th>Créditos</th>
                              <th>1.er parcial<br />/20</th>
                              <th>2.º parcial<br />/20</th>
                              <th>3.er parcial<br />/30</th>
                              <th>Asistencia<br />/30</th>
                              <th>Calificación final<br />/100</th>
                            </tr>
                          </thead>
                          <tbody>
                            {(() => {
                              const normalizar = (valor) => String(valor ?? '').normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase().trim();
const asignaturasPensum = (pensumEstudiante?.cuatrimestres ?? [])
  .flatMap((cuatrimestre) => cuatrimestre.asignaturas ?? []);
                                const filas = new Map();
                              calificaciones.forEach((item, index) => {
                                const horarioCoincidente = horarioPersonal.find((h) => item.idSeccion != null && String(h.idSeccion) === String(item.idSeccion)) ?? (horarioPersonal.length === 1 ? horarioPersonal[0] : null);
                                const nombreAsignatura = item.nombreAsignatura ?? item.nombre_asignatura ?? item.asignatura?.nombre ?? item.asignatura ?? item.materia?.nombre ?? item.nombreMateria ?? item.nombre_materia ?? horarioCoincidente?.asignatura ?? horarioCoincidente?.nombreAsignatura ?? 'Asignatura';
                                const asignaturaPensumCoincidente = asignaturasPensum.find((a) =>
                                  normalizar(a.nombre ?? a.nombreAsignatura ?? a.nombre_asignatura) === normalizar(nombreAsignatura)
                                );
                                const codigo = item.codigoAsignatura ?? item.codigo_asignatura ?? item.asignatura?.codigo ?? item.materia?.codigo ?? item.codigoMateria ?? item.codigo_materia ?? horarioCoincidente?.codigoAsignatura ?? horarioCoincidente?.codigo_asignatura ?? asignaturaPensumCoincidente?.codigo ?? asignaturaPensumCoincidente?.codigoAsignatura ?? asignaturaPensumCoincidente?.codigo_asignatura ?? '—';
                                const clave = `${codigo}-${nombreAsignatura}`;
                                if (!filas.has(clave)) filas.set(clave, { clave, codigo, nombreAsignatura, creditos: item.creditos ?? item.credito ?? item.asignatura?.creditos ?? item.materia?.creditos ?? null, p1: null, p2: null, p3: null, asistencia: null });
                                const fila = filas.get(clave);
                                const nombreEvaluacion = normalizar(item.nombreEvaluacion ?? item.nombre_evaluacion ?? item.evaluacion?.nombre ?? item.nombre ?? '');
                                // La práctica antigua no forma parte del esquema oficial 20 + 20 + 30 + 30.
                                if (/practica de laboratorio|calificacion de prueba/.test(nombreEvaluacion)) return;
                                const nota = Number(item.notaObtenida ?? item.nota_obtenida ?? item.nota ?? NaN);
                                if (!Number.isFinite(nota)) return;
                                if (/(primer|1er|1ro|primera).*parcial|parcial.*(1|i)(\D|$)/.test(nombreEvaluacion)) fila.p1 = nota;
                                else if (/(segundo|2do|2do|segunda).*parcial|parcial.*(2|ii)(\D|$)/.test(nombreEvaluacion)) fila.p2 = nota;
                                else if (/(tercer|3er|3ro|tercera).*parcial|parcial.*(3|iii)(\D|$)/.test(nombreEvaluacion)) fila.p3 = nota;
                                else if (/asistencia/.test(nombreEvaluacion)) fila.asistencia = nota;
                                else {
                                  const maximo = Number(item.notaMaxima ?? item.nota_maxima ?? item.evaluacion?.notaMaxima ?? item.evaluacion?.nota_maxima ?? NaN);
                                  if (maximo === 20 && fila.p1 == null) fila.p1 = nota;
                                  else if (maximo === 20 && fila.p1 != null && fila.p2 == null) fila.p2 = nota;
                                  else if (maximo === 30 && fila.p3 == null) fila.p3 = nota;
                                  else if (maximo === 30 && fila.p3 != null && fila.asistencia == null) fila.asistencia = nota;
                                }
                                if (fila.creditos == null) {
                                  const horarioPorMateria = horarioPersonal.find((h) =>
                                    normalizar(h.asignatura ?? h.nombreAsignatura ?? h.nombre_materia) === normalizar(nombreAsignatura) ||
                                    (codigo !== '—' && String(h.codigoAsignatura ?? h.codigo_asignatura ?? h.codigo ?? '') === String(codigo))
                                  );
                                  const asignaturaPensum = asignaturasPensum.find((a) =>
                                    normalizar(a.nombre ?? a.nombreAsignatura ?? a.nombre_asignatura) === normalizar(nombreAsignatura) ||
                                    (codigo !== '—' && String(a.codigo ?? a.codigoAsignatura ?? a.codigo_asignatura ?? '') === String(codigo))
                                  );
                                  fila.creditos = horarioCoincidente?.creditos ?? horarioCoincidente?.credito ??
                                    horarioPorMateria?.creditos ?? horarioPorMateria?.credito ??
                                    asignaturaPensum?.creditos ?? asignaturaPensum?.credito ?? null;
                                }
                              });
                              return [...filas.values()].map((fila) => {
                                const componentes = [fila.p1, fila.p2, fila.p3, fila.asistencia];
                                const final = componentes.every((valor) => valor != null) ? componentes.reduce((total, valor) => total + valor, 0) : null;
                                return (
                                  <tr key={fila.clave}>
                                    <td>{fila.codigo}</td>
                                    <td>{fila.nombreAsignatura}</td>
                                    <td>{fila.creditos ?? '—'}</td>
                                    <td>{fila.p1 ?? '—'}</td>
                                    <td>{fila.p2 ?? '—'}</td>
                                    <td>{fila.p3 ?? '—'}</td>
                                    <td>{fila.asistencia ?? '—'}</td>
                                    <td className="student-grade-final">{final == null ? '—' : final}</td>
                                  </tr>
                                );
                              });
                            })()}
                          </tbody>
                        </table>
                      </div>
                    )
                  ) : (
                    <>
                      <div className="form-grid" style={{ marginBottom: 20 }}>
                        <label className="form-field"><span>Sección asignada</span>
                          <select value={idSeccionCalificaciones} onChange={(event) => { setIdSeccionCalificaciones(event.target.value); setIdEvaluacionSeleccionada(''); setEvaluaciones([]); setEstudiantesSeccion([]); setCalificacionesSeccion([]); setEditandoCalificacion({}); }} disabled={cargandoSeccionesDocente}>
                            <option value="">Selecciona una sección</option>
                            {seccionesDocente.map((item) => { const id = item.idSeccion ?? item.id_seccion ?? item.seccion?.idSeccion ?? item.seccion?.id_seccion; const codigo = item.codigoSeccion ?? item.codigo_seccion ?? item.seccion?.codigoSeccion ?? item.seccion?.codigo_seccion ?? `Sección ${id}`; const materia = item.nombreAsignatura ?? item.nombre_asignatura ?? item.asignatura ?? ''; return id != null ? <option key={id} value={id}>{codigo}{materia ? ` — ${materia}` : ''}</option> : null; })}
                          </select>
                        </label>
                      </div>
                      {idSeccionCalificaciones && (() => { const seccion = seccionesDocente.find((item) => String(item.idSeccion ?? item.id_seccion ?? item.seccion?.idSeccion ?? item.seccion?.id_seccion) === String(idSeccionCalificaciones)); const codigo = seccion?.codigoSeccion ?? seccion?.codigo_seccion ?? idSeccionCalificaciones; const materia = seccion?.nombreAsignatura ?? seccion?.nombre_asignatura ?? seccion?.asignatura; const recinto = seccion?.nombreRecinto ?? seccion?.nombre_recinto ?? seccion?.recinto; return <p className="students-message">{materia ? <><strong>Asignatura:</strong> {materia} &nbsp; </> : null}{recinto ? <><strong>Recinto:</strong> {recinto} &nbsp; </> : null}<strong>Sección:</strong> {codigo}</p>; })()}
                      <div className="grades-roster-wrap">
                        <h3>Calificaciones de estudiantes</h3>
                        {cargandoEvaluaciones || cargandoCalificaciones ? (
                          <p className="students-message">Cargando estudiantes y calificaciones...</p>
                        ) : estudiantesSeccion.length ? (
                          <div className="table-responsive">
                            <table className="data-table grades-roster-table">
                              <thead><tr><th>Estudiante</th><th>Matrícula</th><th>P1 (20)</th><th>P2 (20)</th><th>PA (30)</th><th>AS (30)</th><th>Total (100)</th><th>Acciones</th></tr></thead>
                              <tbody>
                                {estudiantesSeccion.map((item) => {
                                  const idDetalle = item.idDetalle ?? item.id_detalle;
                                  const componentes = [
                                    { clave: 'p1', titulo: 'primer parcial', maximo: 20, patrones: ['primer parcial', 'p1'] },
                                    { clave: 'p2', titulo: 'segundo parcial', maximo: 20, patrones: ['segundo parcial', 'p2'] },
                                    { clave: 'pa', titulo: 'tercer parcial', maximo: 30, patrones: ['tercer parcial', 'parcial final', 'pa'] },
                                    { clave: 'as', titulo: 'asistencia', maximo: 30, patrones: ['asistencia', 'as'] },
                                  ];
                                  const celdas = componentes.map((componente) => {
                                    const evaluacion = evaluaciones.find((ev) => {
                                      const nombre = String(ev.nombre ?? '').normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase().trim();
                                      return componente.patrones.some((patron) => patron.length <= 2 ? nombre === patron : nombre.includes(patron));
                                    });
                                    const idEvaluacion = evaluacion?.idEvaluacion ?? evaluacion?.id_evaluacion;
                                    const nota = calificacionesSeccion.find((cal) => String(cal.idDetalle ?? cal.id_detalle) === String(idDetalle) && String(cal.idEvaluacion ?? cal.id_evaluacion) === String(idEvaluacion) && (cal.idCalificacion ?? cal.id_calificacion) != null);
                                    const clave = `${idDetalle}-${idEvaluacion}`;
                                    const borrador = editandoCalificacion[clave] ?? {};
                                    const valor = borrador.nota ?? nota?.notaObtenida ?? nota?.nota_obtenida ?? '';
                                    return { ...componente, evaluacion, nota, clave, valor };
                                  });
                                  const valores = celdas.map((celda) => celda.valor === '' ? null : Number(celda.valor));
                                  const total = valores.every((valor) => valor != null && Number.isFinite(valor)) ? valores.reduce((suma, valor) => suma + valor, 0) : null;
                                  return (
                                    <tr key={idDetalle}>
                                      <td><strong>{item.nombreCompleto ?? item.nombre_completo ?? `${item.nombres ?? item.nombre ?? ''} ${item.apellidos ?? ''}`}</strong></td>
                                      <td>{item.matricula ?? item.codigoMatricula ?? item.codigo_matricula ?? '—'}</td>
                                      {celdas.map((celda) => (
                                        <td key={celda.clave}>
                                          <input aria-label={`${celda.titulo} de ${item.nombreCompleto ?? item.nombre_completo ?? item.nombres ?? 'estudiante'}`} type="number" min="0" max={celda.maximo} step="0.01" value={celda.valor} disabled={!celda.evaluacion} title={celda.evaluacion ? `${celda.evaluacion.nombre} / ${celda.maximo}` : `Falta configurar ${celda.titulo}`} onChange={(event) => { const valor = event.target.value; if (valor !== '' && Number(valor) > celda.maximo) { setErrorCalificaciones(`${celda.titulo}: el máximo permitido es ${celda.maximo}.`); return; } setErrorCalificaciones(''); setEditandoCalificacion((actual) => ({ ...actual, [celda.clave]: { ...actual[celda.clave], nota: valor } })); }} style={{ width: 72 }} />
                                          {celda.nota ? <button type="button" className="secondary-button" title={`Eliminar ${celda.titulo}`} disabled={guardandoNota === (celda.nota.idCalificacion ?? celda.nota.id_calificacion)} onClick={() => eliminarCalificacionFila(celda.nota)}>×</button> : null}
                                        </td>
                                      ))}
                                      <td className="student-grade-final">{total == null ? 'Pendiente' : total.toFixed(2).replace(/\.00$/, '')}</td>
                                      <td><button type="button" className="primary-button" disabled={guardandoNota != null || !celdas.some((celda) => celda.evaluacion && (editandoCalificacion[celda.clave]?.nota !== undefined))} onClick={async () => { for (const celda of celdas) { if (celda.evaluacion && editandoCalificacion[celda.clave]?.nota !== undefined) await guardarNotaComponente(item, celda.evaluacion, celda.maximo); } }}>Guardar cambios</button></td>
                                    </tr>
                                  );
                                })}
                              </tbody>
                            </table>
                          </div>
                        ) : <p className="students-message">No hay estudiantes inscritos en esta sección.</p>}
                      </div>
                      {cargandoEvaluaciones || cargandoCalificaciones ? <p className="students-message">Cargando información...</p> : null}
                      {!cargandoEvaluaciones && idSeccionCalificaciones && evaluaciones.length === 0 && !errorCalificaciones ? <p className="students-message">No hay evaluaciones configuradas para esta sección.</p> : null}
                      {idSeccionCalificaciones && !cargandoCalificaciones && estudiantesSeccion.length === 0 && !errorCalificaciones ? <p className="students-message">No hay estudiantes activos inscritos en esta sección.</p> : null}
                      {errorCalificaciones ? <p className="students-message">{errorCalificaciones}</p> : null}
                      {mensajeCalificaciones ? <p className="students-message">{mensajeCalificaciones}</p> : null}
                    </>
                  )}
                </div>
              ) : activePage === 'Mi horario' ? (
                <div className="module-panel teacher-schedule-panel">
                  <div className="module-panel-heading"><div><span className="section-kicker">PLANIFICACIÓN SEMANAL</span><h2>Mi horario de clases</h2><p>Asignaturas, aulas y horarios asignados.</p></div></div>
                  {cargandoHorario ? <p className="students-message">Cargando horario...</p> : errorHorario ? <p className="students-message">{errorHorario}</p> : horarioPersonal.length === 0 ? <p className="students-message">Todavía no hay clases asignadas para mostrar.</p> : (
                    <div className="table-responsive"><table className="data-table"><thead><tr><th>Día</th><th>Hora</th><th>Asignatura</th><th>Sección</th><th>Aula</th><th>Docente</th></tr></thead><tbody>{horarioPersonal.map((clase, index) => <tr key={clase.idHorario ?? index}><td>{clase.diaSemana ?? '—'}</td><td>{clase.horaInicio ?? '—'} – {clase.horaFin ?? '—'}</td><td>{clase.asignatura ?? '—'}</td><td>{clase.codigoSeccion ?? '—'}</td><td>{clase.codigoAula ?? '—'}</td><td>{clase.docente ?? '—'}</td></tr>)}</tbody></table></div>
                  )}
                </div>
              ) : activePage === 'Mis asignaturas' ? (
                <div className="module-panel student-subjects-panel">
                  <div className="module-panel-heading">
                    <div>
                      <span className="section-kicker">PERÍODO ACTUAL</span>
                      <h2>Mis asignaturas</h2>
                      <p>Asignaturas en las que estás inscrito durante el período académico actual.</p>
                    </div>
                  </div>
                  {cargandoHorario ? (
                    <p className="students-message">Cargando tus asignaturas...</p>
                  ) : errorHorario ? (
                    <p className="students-message students-error">{errorHorario}</p>
                  ) : (() => {
                    const items = [...new Map(
                      horarioPersonal
                        .filter((item) => item.asignatura)
                        .map((item) => [item.idSeccion ?? item.codigoSeccion ?? item.asignatura, item])
                    ).values()];

                    return items.length ? (
                      <div className="table-responsive student-subjects-table-wrap">
                        <table className="data-table student-subjects-table">
                          <thead>
                            <tr><th>Asignatura</th><th>Sección</th><th>Docente</th><th>Modalidad</th></tr>
                          </thead>
                          <tbody>
                            {items.map((item, index) => (
                              <tr key={item.idSeccion ?? item.codigoSeccion ?? index}>
                                <td><strong>{item.asignatura}</strong></td>
                                <td>{item.codigoSeccion ?? '—'}</td>
                                <td>{item.docente ?? '—'}</td>
                                <td>{item.modalidad ?? '—'}</td>
                              </tr>
                            ))}
                          </tbody>
                        </table>
                      </div>
                    ) : (
                      <div className="module-empty student-subjects-empty">
                        <h3>No tienes asignaturas inscritas</h3>
                        <p>Cuando registres asignaturas para el período actual, aparecerán en esta sección.</p>
                      </div>
                    );
                  })()}
                </div>
              ) : activePage === 'Mi carrera' ? (
                <div className="module-panel student-career-panel">
                  <div className="module-panel-heading student-career-heading">
                    <div>
                      <span className="section-kicker">EXPEDIENTE ACADÉMICO</span>
                      <h2>Mi carrera</h2>
                      <p>Consulta tu programa académico y el plan de estudio completo.</p>
                    </div>
                  </div>

                  {cargandoPensum ? (
                    <p className="students-message">Cargando información de tu carrera y pensum...</p>
                  ) : errorPensum ? (
                    <p className="students-message students-error">{errorPensum}</p>
                  ) : pensumEstudiante ? (
                    <>
                      <div className="student-career-summary">
                        <div className="student-career-main-info">
                          <span className="student-career-label">PROGRAMA ACADÉMICO</span>
                          <h3>{pensumEstudiante.nombreCarrera ?? 'Carrera universitaria'}</h3>
                          <p>{pensumEstudiante.tituloOtorgado ?? 'Título no especificado'}</p>
                        </div>
                        <div className="student-career-version">
                          <span>Versión del pensum</span>
                          <strong>{pensumEstudiante.version ?? '—'}</strong>
                        </div>
                      </div>

                      <div className="student-career-metrics">
                        <article className="student-career-metric">
                          <span>Duración</span>
                          <strong>{pensumEstudiante.duracionCuatrimestres ?? '—'}</strong>
                          <small>Cuatrimestres</small>
                        </article>
                        <article className="student-career-metric">
                          <span>Asignaturas</span>
                          <strong>{pensumEstudiante.totalAsignaturas ?? 0}</strong>
                          <small>En el plan de estudio</small>
                        </article>
                        <article className="student-career-metric">
                          <span>Créditos totales</span>
                          <strong>{pensumEstudiante.totalCreditos ?? 0}</strong>
                          <small>Créditos académicos</small>
                        </article>
                      </div>

                      <div className="student-curriculum-section">
                        <div className="student-curriculum-heading">
                          <div>
                            <span className="section-kicker">MAPA CURRICULAR</span>
                            <h3>Pensum académico</h3>
                          </div>
                          <span className="student-curriculum-count">
                            {(pensumEstudiante.cuatrimestres ?? []).length} cuatrimestres
                          </span>
                        </div>

                        {(pensumEstudiante.cuatrimestres ?? []).length === 0 ? (
                          <p className="students-message">Este plan todavía no tiene asignaturas organizadas.</p>
                        ) : (
                          <div className="student-curriculum-list">
                            {(pensumEstudiante.cuatrimestres ?? []).map((cuatrimestre) => {
                              const asignaturas = cuatrimestre.asignaturas ?? [];
                              const creditosCuatrimestre = asignaturas.reduce(
                                (total, asignatura) => total + Number(asignatura.creditos ?? 0), 0
                              );

                              return (
                                <section className="student-term-card" key={cuatrimestre.numero}>
                                  <div className="student-term-heading">
                                    <div>
                                      <span className="student-term-kicker">PLAN DE ESTUDIO</span>
                                      <h4>{cuatrimestre.numero}° cuatrimestre</h4>
                                    </div>
                                    <span className="student-term-credits">{creditosCuatrimestre} créditos</span>
                                  </div>
                                  <div className="table-responsive">
                                    <table className="data-table student-term-table">
                                      <thead>
                                        <tr><th>Código</th><th>Asignatura</th><th>Créditos</th><th>Tipo</th><th>Prerrequisitos</th></tr>
                                      </thead>
                                      <tbody>
                                        {asignaturas.map((asignatura) => (
                                          <tr key={asignatura.idAsignatura ?? asignatura.codigo}>
                                            <td>{asignatura.codigo ?? '—'}</td>
                                            <td><strong>{asignatura.nombre ?? 'Asignatura'}</strong></td>
                                            <td>{asignatura.creditos ?? 0}</td>
                                            <td>{asignatura.obligatoria ? 'Obligatoria' : 'Electiva'}</td>
                                            <td>
                                              {(asignatura.prerrequisitos ?? []).length
                                                ? asignatura.prerrequisitos.map((requisito) => requisito.codigo ?? requisito.nombre).filter(Boolean).join(', ')
                                                : 'Ninguno'}
                                            </td>
                                          </tr>
                                        ))}
                                      </tbody>
                                    </table>
                                  </div>
                                </section>
                              );
                            })}
                          </div>
                        )}
                      </div>
                    </>
                  ) : (
                    <div className="module-empty student-career-empty">
                      <h3>No hay un pensum disponible</h3>
                      <p>No se recibió información del plan de estudio asociado a tu cuenta.</p>
                    </div>
                  )}
                </div>
              ) : activePage === 'Mis secciones' ? (
                <div className="module-panel teacher-sections-panel"><div className="module-panel-heading"><div><span className="section-kicker">CARGA DOCENTE</span><h2>Mis secciones</h2><p>Secciones académicas asignadas a tu usuario.</p></div></div>{cargandoSeccionesDocente ? <p className="students-message">Cargando secciones...</p> : errorSeccionesDocente ? <p className="students-message students-error">{errorSeccionesDocente}</p> : seccionesDocente.length ? <div className="table-responsive"><table className="data-table"><thead><tr><th>Sección</th><th>Asignatura</th><th>Recinto</th></tr></thead><tbody>{seccionesDocente.map((item,index) => { const id = item.idSeccion ?? item.id_seccion ?? item.seccion?.idSeccion ?? item.seccion?.id_seccion; const codigo = item.codigoSeccion ?? item.codigo_seccion ?? item.seccion?.codigoSeccion ?? item.seccion?.codigo_seccion ?? `Sección ${id ?? ''}`; const asignatura = item.nombreAsignatura ?? item.nombre_asignatura ?? item.asignatura ?? item.seccion?.nombreAsignatura ?? item.seccion?.asignatura ?? '—'; const recinto = item.nombreRecinto ?? item.nombre_recinto ?? item.recinto ?? item.seccion?.nombreRecinto ?? item.seccion?.recinto ?? '—'; return <tr key={id ?? index}><td>{codigo}</td><td>{asignatura}</td><td>{recinto}</td></tr>; })}</tbody></table></div> : <p className="students-message">No hay secciones asignadas para mostrar todavía.</p>}</div>
              ) : activePage === 'Mis estudiantes' ? (
                <div className="module-panel teacher-students-panel">
                  <div className="module-panel-heading"><div><span className="section-kicker">GRUPOS DOCENTES</span><h2>Estudiantes de mis secciones</h2><p>Estudiantes inscritos en las secciones que tienes asignadas.</p></div></div>
                  {cargandoSeccionesDocente || cargandoEstudiantesDocente ? (
                    <p className="students-message">Cargando estudiantes...</p>
                  ) : errorSeccionesDocente ? (
                    <p className="students-message students-error">{errorSeccionesDocente}</p>
                  ) : errorEstudiantesDocente ? (
                    <p className="students-message students-error">{errorEstudiantesDocente}</p>
                  ) : estudiantesDocente.length === 0 ? (
                    <p className="students-message">No hay estudiantes inscritos en tus secciones.</p>
                  ) : (
                    <div className="table-responsive"><table className="data-table"><thead><tr><th>Estudiante</th><th>Matrícula</th><th>Correo</th><th>Sección</th></tr></thead><tbody>
                      {estudiantesDocente.map((item, index) => <tr key={item.idDetalle ?? item.id_detalle ?? item.idEstudiante ?? item.id_estudiante ?? item.matricula ?? index}><td>{item.nombres ?? item.nombre ?? '—'} {item.apellidos ?? ''}</td><td>{item.matricula ?? item.codigoMatricula ?? item.codigo_matricula ?? '—'}</td><td>{item.correo ?? item.email ?? '—'}</td><td>{item.codigoSeccion ?? '—'}</td></tr>)}
                    </tbody></table></div>
                  )}
                </div>
              ) : (
                <div className="module-panel"><div className="module-empty"><h3>{activePage}</h3><p>{activePage === 'Mis calificaciones' || activePage === 'Calificaciones' ? 'Las calificaciones requieren el endpoint de notas publicadas o gestión de evaluaciones.' : 'Este apartado estará disponible cuando el servicio académico exponga sus datos.'}</p></div></div>
              )}
              <footer className="page-footer"><span>© 2026 Universidad NOVA</span><span>INNOVATION THROUGH KNOWLEDGE</span></footer>
            </section>
          ) : (
            <section className="module-page">
              <div className="module-heading">
                <span className="section-kicker">GESTIÓN INSTITUCIONAL</span>
                <h1>{activePage}</h1>
                <p>{moduleDescriptions[activePage]}</p>
              </div>

              {activePage === 'Estudiantes' ? (
                <>
                  <div className="module-panel students-panel">
                    <div className="module-panel-heading">
                      <div>
                        <span className="section-kicker">GESTIÓN ACADÉMICA</span>
                        <h2>Directorio de estudiantes</h2>
                        <p>Consulta y administra la comunidad estudiantil.</p>
                      </div>

                      <button
                        type="button"
                        className="module-action"
                        onClick={() => {
                          setEditingStudent(null);
                          setStudentForm({
                            nombres: '',
                            apellidos: '',
                            documentoIdentidad: '',
                            fechaNacimiento: '',
                            correo: '',
                            telefono: '',
                            direccion: '',
                          });
                          setStudentMessage('');
                          setStudentFormError('');
                          setShowStudentModal(true);
                        }}
                      >
                        + Nuevo estudiante
                      </button>

                      <label className="students-search">
                        <Search size={17} />
                        <input
                          type="text"
                          placeholder="Buscar estudiante..."
                          value={studentSearch}
                          onChange={(e) => setStudentSearch(e.target.value)}
                        />
                      </label>
                    </div>

                    {loadingStudents ? (
                      <div className="students-message">
                        Cargando estudiantes...
                      </div>
                    ) : studentsError ? (
                      <div className="students-message students-error">
                        {studentsError}
                      </div>
                    ) : filteredStudents.length === 0 ? (
                      <div className="students-message">
                        No se encontraron estudiantes.
                      </div>
                    ) : (
                      <div className="students-table-wrapper">
                        <table className="students-table">
                          <thead>
                            <tr>
                              <th>ID</th>
                              <th>Estudiante</th>
                              <th>Documento</th>
                              <th>Correo electrónico</th>
                              <th>Teléfono</th>
                              <th>Estado</th>
                              <th>Acciones</th>
                            </tr>
                          </thead>

                          <tbody>
                            {filteredStudents.map((student) => (
                              <tr key={student.idSolicitante}>
                                <td>#{student.idSolicitante}</td>

                                <td>
                                  <strong>
                                    {student.nombres} {student.apellidos}
                                  </strong>
                                </td>

                                <td>{student.documentoIdentidad}</td>
                                <td>{student.correo}</td>
                                <td>{student.telefono}</td>

                                <td>
                                  <button
                                    type="button"
                                    className={`student-status-toggle ${
                                      student.estado === 'Activo' ? 'is-active' : 'is-inactive'
                                    }`}
                                    onClick={() => handleStudentStatus(student)}
                                    title="Cambiar estado del estudiante"
                                  >
                                    {student.estado}
                                  </button>
                                </td>

                                <td>
                                  <button
                                    type="button"
                                    className="table-action-btn"
                                    onClick={() => openEditStudent(student)}
                                    aria-label={`Editar a ${student.nombres} ${student.apellidos}`}
                                  >
                                    <Pencil size={16} />
                                  </button>
                                </td>
                              </tr>
                            ))}
                          </tbody>
                        </table>
                      </div>
                    )}
                  </div>

                  {showStudentModal && (
                    <div
                      className="student-modal-overlay"
                      onMouseDown={(e) => {
                        if (e.target === e.currentTarget && !savingStudent) {
                          setShowStudentModal(false);
                        }
                      }}
                    >
                      <div className="student-modal">
                        <div className="student-modal-header">
                          <div>
                            <span className="section-kicker">GESTIÓN ACADÉMICA</span>
                            <h2>
                              {editingStudent ? 'Editar estudiante' : 'Nuevo estudiante'}
                            </h2>

                            <p>
                              {editingStudent
                                ? 'Modifica la información del expediente.'
                                : 'Introduce los datos del nuevo registro.'}
                            </p>
                          </div>

                          <button
                            type="button"
                            className="student-modal-close"
                            onClick={() => setShowStudentModal(false)}
                            disabled={savingStudent}
                            aria-label="Cerrar"
                          >
                            <X size={20} />
                          </button>
                        </div>

                        <form onSubmit={handleStudentSubmit}>
                          <div className="student-form-grid">
                            <label>
                              Nombres *
                              <input
                                name="nombres"
                                value={studentForm.nombres}
                                onChange={handleStudentChange}
                                required
                                maxLength={100}
                                placeholder="Nombres"
                              />
                            </label>

                            <label>
                              Apellidos *
                              <input
                                name="apellidos"
                                value={studentForm.apellidos}
                                onChange={handleStudentChange}
                                required
                                maxLength={100}
                                placeholder="Apellidos"
                              />
                            </label>

                            <label className="form-full">
                              Documento de identidad *
                              <input
                                name="documentoIdentidad"
                                value={studentForm.documentoIdentidad}
                                onChange={handleStudentChange}
                                required
                                maxLength={30}
                                placeholder="Documento de identidad"
                              />
                            </label>

                            <label className="form-full">
                              Correo electrónico *
                              <input
                                type="email"
                                name="correo"
                                value={studentForm.correo}
                                onChange={handleStudentChange}
                                required
                                maxLength={150}
                                placeholder="correo@nova.edu.do"
                              />
                            </label>

                            <label>
                              Teléfono
                              <input
                                name="telefono"
                                value={studentForm.telefono}
                                onChange={handleStudentChange}
                                maxLength={30}
                                placeholder="809-000-0000"
                              />
                            </label>

                            <label>
                              Fecha de nacimiento
                              <input
                                type="date"
                                name="fechaNacimiento"
                                value={studentForm.fechaNacimiento}
                                onChange={handleStudentChange}
                              />
                            </label>

                            <label className="form-full">
                              Dirección
                              <input
                                name="direccion"
                                value={studentForm.direccion}
                                onChange={handleStudentChange}
                                maxLength={250}
                                placeholder="Dirección del estudiante"
                              />
                            </label>
                          </div>

                          {studentFormError && (
                            <p className="student-form-error">{studentFormError}</p>
                          )}

                          {studentMessage && (
                            <p className="student-form-success">{studentMessage}</p>
                          )}

                          <div className="student-form-actions">
                            <button
                              type="button"
                              className="student-cancel-button"
                              onClick={() => setShowStudentModal(false)}
                              disabled={savingStudent}
                            >
                              Cancelar
                            </button>

                            <button
                              type="submit"
                              className="module-action"
                              disabled={savingStudent}
                            >
                              {savingStudent
                                ? 'Guardando...'
                                : editingStudent
                                  ? 'Guardar cambios'
                                  : 'Registrar estudiante'}
                            </button>
                          </div>
                        </form>
                      </div>
                    </div>
                  )}
                </>
              ) : activePage === 'Admisiones' ? (
                <div className="module-panel students-panel">
                  <div className="module-panel-heading">
                    <div>
                      <span className="section-kicker">GESTIÓN ACADÉMICA</span>
                      <h2>Solicitudes de admisión</h2>
                      <p>Consulta y actualiza el estado de las solicitudes recibidas.</p>
                    </div>
                    <label className="students-search">
                      <Search size={17} />
                      <input
                        type="text"
                        placeholder="Buscar por ID, estado u observación..."
                        value={admissionSearch}
                        onChange={(e) => setAdmissionSearch(e.target.value)}
                      />
                    </label>
                    <select
                      value={admissionFilter}
                      onChange={(e) => setAdmissionFilter(e.target.value)}
                      aria-label="Filtrar solicitudes por estado"
                      style={{
                        minHeight: '44px',
                        padding: '0 14px',
                        border: '1px solid rgba(31, 58, 61, 0.14)',
                        borderRadius: '10px',
                        background: '#fff',
                        color: '#20383C',
                      }}
                    >
                      <option value="Todos">Todos los estados</option>
                      <option value="Pendiente">Pendientes</option>
                      <option value="Aprobada">Aprobadas</option>
                      <option value="Rechazada">Rechazadas</option>
                    </select>
                  </div>

                  {admissionMessage && (
                    <p className="student-form-success">{admissionMessage}</p>
                  )}

                  {loadingAdmissions ? (
                    <div className="students-message">Cargando solicitudes...</div>
                  ) : admissionsError ? (
                    <div className="students-message students-error">{admissionsError}</div>
                  ) : filteredAdmissions.length === 0 ? (
                    <div className="students-message">No se encontraron solicitudes.</div>
                  ) : (
                    <div className="students-table-wrapper">
                      <table className="students-table">
                        <thead>
                          <tr>
                            <th>Solicitud</th>
                            <th>Solicitante</th>
                            <th>Carrera</th>
                            <th>Recinto</th>
                            <th>Fecha</th>
                            <th>Estado</th>
                            <th>Observaciones</th>
                            <th>Actualizar</th>
                          </tr>
                        </thead>
                        <tbody>
                          {filteredAdmissions.map((solicitud) => (
                            <tr key={solicitud.idSolicitud}>
                              <td>#{solicitud.idSolicitud}</td>
                              <td>#{solicitud.idSolicitante}</td>
                              <td>#{solicitud.idCarrera}</td>
                              <td>#{solicitud.idRecinto}</td>
                              <td>{solicitud.fechaSolicitud ?? '—'}</td>
                              <td>
                                <span
                                  className={`student-status-toggle ${
                                    solicitud.estado === 'Aprobada'
                                      ? 'is-active'
                                      : solicitud.estado === 'Rechazada'
                                        ? 'is-inactive'
                                        : ''
                                  }`}
                                >
                                  {solicitud.estado}
                                </span>
                              </td>
                              <td>{solicitud.observaciones || '—'}</td>
                              <td>
                                <select
                                  value={solicitud.estado ?? 'Pendiente'}
                                  disabled={updatingAdmission === solicitud.idSolicitud}
                                  onChange={(e) =>
                                    handleAdmissionStatus(solicitud, e.target.value)
                                  }
                                  aria-label={`Actualizar estado de solicitud ${solicitud.idSolicitud}`}
                                  style={{
                                    minHeight: '36px',
                                    maxWidth: '145px',
                                    padding: '0 8px',
                                    border: '1px solid rgba(31, 58, 61, 0.14)',
                                    borderRadius: '8px',
                                    background: '#fff',
                                    color: '#20383C',
                                  }}
                                >
                                  <option value="Pendiente">Pendiente</option>
                                  <option value="Aprobada">Aprobada</option>
                                  <option value="Rechazada">Rechazada</option>
                                </select>
                                {updatingAdmission === solicitud.idSolicitud && (
                                  <small> Guardando...</small>
                                )}
                              </td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                  )}
                </div>
              ) : activePage === 'Carreras' ? (
                <>
                  <div className="module-panel students-panel">
                    <div className="module-panel-heading">
                      <div>
                        <span className="section-kicker">GESTIÓN ACADÉMICA</span>
                        <h2>Oferta académica</h2>
                        <p>Consulta y administra las carreras que ofrece la Universidad NOVA.</p>
                      </div>
                      <button
                        type="button"
                        className="module-action"
                        onClick={() => {
                          setEditingCareer(null);
                          setCareerForm(emptyCareerForm);
                          setCareerMessage('');
                          setCareerFormError('');
                          setShowCareerModal(true);
                        }}
                      >
                        + Nueva carrera
                      </button>
                      <label className="students-search">
                        <Search size={17} />
                        <input
                          type="text"
                          placeholder="Buscar carrera..."
                          value={careerSearch}
                          onChange={(e) => setCareerSearch(e.target.value)}
                        />
                      </label>
                    </div>

                    {careerMessage && <p className="student-form-success">{careerMessage}</p>}
                    {loadingCareers ? (
                      <div className="students-message">Cargando carreras...</div>
                    ) : careersError ? (
                      <div className="students-message students-error">{careersError}</div>
                    ) : filteredCareers.length === 0 ? (
                      <div className="students-message">No se encontraron carreras registradas.</div>
                    ) : (
                      <div className="students-table-wrapper">
                        <table className="students-table">
                          <thead>
                            <tr>
                              <th>ID</th>
                              <th>Código</th>
                              <th>Carrera</th>
                              <th>Título otorgado</th>
                              <th>Duración</th>
                              <th>Escuela</th>
                              <th>Estado</th>
                              <th>Acciones</th>
                            </tr>
                          </thead>
                          <tbody>
                            {filteredCareers.map((career) => {
                              const id = career.idCarrera ?? career.id_carrera;
                              const duracion = career.duracionCuatrimestres ?? career.duracion_cuatrimestres;
                              return (
                                <tr key={id}>
                                  <td>#{id}</td>
                                  <td>{career.codigo}</td>
                                  <td><strong>{career.nombre}</strong></td>
                                  <td>{career.tituloOtorgado ?? career.titulo_otorgado ?? '—'}</td>
                                  <td>{duracion ? `${duracion} cuatrimestres` : '—'}</td>
                                  <td>#{career.idEscuela ?? career.id_escuela ?? '—'}</td>
                                  <td>
                                    <button
                                      type="button"
                                      className={`student-status-toggle ${
                                        String(career.estado ?? '').toLowerCase() === 'activa' ? 'is-active' : 'is-inactive'
                                      }`}
                                      onClick={() => handleCareerStatus(career)}
                                      title="Cambiar estado de la carrera"
                                    >
                                      {career.estado ?? 'Sin estado'}
                                    </button>
                                  </td>
                                  <td>
                                    <button
                                      type="button"
                                      className="table-action-btn"
                                      onClick={() => openEditCareer(career)}
                                      aria-label={`Editar carrera ${career.nombre}`}
                                    >
                                      <Pencil size={16} />
                                    </button>
                                  </td>
                                </tr>
                              );
                            })}
                          </tbody>
                        </table>
                      </div>
                    )}
                  </div>

                  {showCareerModal && (
                    <div
                      className="student-modal-overlay"
                      onMouseDown={(e) => {
                        if (e.target === e.currentTarget && !savingCareer) {
                          setShowCareerModal(false);
                        }
                      }}
                    >
                      <div className="student-modal">
                        <div className="student-modal-header">
                          <div>
                            <span className="section-kicker">GESTIÓN ACADÉMICA</span>
                            <h2>{editingCareer ? 'Editar carrera' : 'Nueva carrera'}</h2>
                            <p>Completa la información del programa académico.</p>
                          </div>
                          <button
                            type="button"
                            className="student-modal-close"
                            onClick={() => setShowCareerModal(false)}
                            disabled={savingCareer}
                            aria-label="Cerrar"
                          >
                            <X size={20} />
                          </button>
                        </div>

                        <form onSubmit={handleCareerSubmit}>
                          <div className="student-form-grid">
                            <label>
                              ID de escuela *
                              <input
                                type="number"
                                name="idEscuela"
                                min="1"
                                value={careerForm.idEscuela}
                                onChange={handleCareerChange}
                                required
                              />
                            </label>
                            <label>
                              Código *
                              <input
                                name="codigo"
                                value={careerForm.codigo}
                                onChange={handleCareerChange}
                                required
                                maxLength={30}
                                placeholder="Ej. DES-001"
                              />
                            </label>
                            <label className="form-full">
                              Nombre de la carrera *
                              <input
                                name="nombre"
                                value={careerForm.nombre}
                                onChange={handleCareerChange}
                                required
                                maxLength={150}
                                placeholder="Nombre del programa académico"
                              />
                            </label>
                            <label className="form-full">
                              Título otorgado *
                              <input
                                name="tituloOtorgado"
                                value={careerForm.tituloOtorgado}
                                onChange={handleCareerChange}
                                required
                                maxLength={150}
                                placeholder="Ej. Técnico Superior en..."
                              />
                            </label>
                            <label>
                              Duración (cuatrimestres) *
                              <input
                                type="number"
                                name="duracionCuatrimestres"
                                min="1"
                                step="1"
                                value={careerForm.duracionCuatrimestres}
                                onChange={handleCareerChange}
                                required
                              />
                            </label>
                          </div>

                          {careerFormError && <p className="student-form-error">{careerFormError}</p>}
                          {careerMessage && <p className="student-form-success">{careerMessage}</p>}

                          <div className="student-form-actions">
                            <button
                              type="button"
                              className="student-cancel-button"
                              onClick={() => setShowCareerModal(false)}
                              disabled={savingCareer}
                            >
                              Cancelar
                            </button>
                            <button type="submit" className="module-action" disabled={savingCareer}>
                              {savingCareer ? 'Guardando...' : editingCareer ? 'Guardar cambios' : 'Registrar carrera'}
                            </button>
                          </div>
                        </form>
                      </div>
                    </div>
                  )}
                </>
              ) : activePage === 'Docentes' ? (
                <>
                  <div className="module-panel students-panel">
                    <div className="module-panel-heading">
                      <div>
                        <span className="section-kicker">GESTIÓN ACADÉMICA</span>
                        <h2>Directorio de docentes</h2>
                        <p>Consulta y administra la información del personal docente.</p>
                      </div>

                      <button
                        type="button"
                        className="module-action"
                        onClick={() => {
                          setEditingTeacher(null);
                          setTeacherForm({
                            documentoIdentidad: '',
                            nombres: '',
                            apellidos: '',
                            correo: '',
                            telefono: '',
                            especialidad: '',
                            fechaContratacion: '',
                          });
                          setTeacherMessage('');
                          setTeacherFormError('');
                          setShowTeacherModal(true);
                        }}
                      >
                        + Nuevo docente
                      </button>

                      <label className="students-search">
                        <Search size={17} />
                        <input
                          type="text"
                          placeholder="Buscar docente..."
                          value={teacherSearch}
                          onChange={(e) => setTeacherSearch(e.target.value)}
                        />
                      </label>
                    </div>

                    {loadingTeachers ? (
                      <div className="students-message">Cargando docentes...</div>
                    ) : teachersError ? (
                      <div className="students-message students-error">{teachersError}</div>
                    ) : filteredTeachers.length === 0 ? (
                      <div className="students-message">No se encontraron docentes.</div>
                    ) : (
                      <div className="students-table-wrapper">
                        <table className="students-table">
                          <thead>
                            <tr>
                              <th>ID</th>
                              <th>Docente</th>
                              <th>Documento</th>
                              <th>Correo electrónico</th>
                              <th>Especialidad</th>
                              <th>Contratación</th>
                              <th>Estado</th>
                              <th>Acciones</th>
                            </tr>
                          </thead>
                          <tbody>
                            {filteredTeachers.map((teacher) => (
                              <tr key={teacher.idDocente}>
                                <td>#{teacher.idDocente}</td>
                                <td>
                                  <strong>{teacher.nombres} {teacher.apellidos}</strong>
                                </td>
                                <td>{teacher.documentoIdentidad}</td>
                                <td>{teacher.correo}</td>
                                <td>{teacher.especialidad || '—'}</td>
                                <td>{teacher.fechaContratacion || '—'}</td>
                                <td>
                                  <button
                                    type="button"
                                    className={`student-status-toggle ${
                                      teacher.estado === 'Activo' ? 'is-active' : 'is-inactive'
                                    }`}
                                    onClick={() => handleTeacherStatus(teacher)}
                                    title="Cambiar estado del docente"
                                  >
                                    {teacher.estado}
                                  </button>
                                </td>
                                <td>
                                  <button
                                    type="button"
                                    className="table-action-btn"
                                    onClick={() => openEditTeacher(teacher)}
                                    aria-label={`Editar a ${teacher.nombres} ${teacher.apellidos}`}
                                  >
                                    <Pencil size={16} />
                                  </button>
                                </td>
                              </tr>
                            ))}
                          </tbody>
                        </table>
                      </div>
                    )}
                  </div>

                  {showTeacherModal && (
                    <div
                      className="student-modal-overlay"
                      onMouseDown={(e) => {
                        if (e.target === e.currentTarget && !savingTeacher) {
                          setShowTeacherModal(false);
                        }
                      }}
                    >
                      <div className="student-modal">
                        <div className="student-modal-header">
                          <div>
                            <span className="section-kicker">GESTIÓN ACADÉMICA</span>
                            <h2>{editingTeacher ? 'Editar docente' : 'Nuevo docente'}</h2>
                            <p>
                              {editingTeacher
                                ? 'Modifica la información del docente.'
                                : 'Introduce los datos del nuevo docente.'}
                            </p>
                          </div>
                          <button
                            type="button"
                            className="student-modal-close"
                            onClick={() => setShowTeacherModal(false)}
                            disabled={savingTeacher}
                            aria-label="Cerrar"
                          >
                            <X size={20} />
                          </button>
                        </div>

                        <form onSubmit={handleTeacherSubmit}>
                          <div className="student-form-grid">
                            <label>
                              Nombres *
                              <input name="nombres" value={teacherForm.nombres} onChange={handleTeacherChange} required maxLength={100} />
                            </label>
                            <label>
                              Apellidos *
                              <input name="apellidos" value={teacherForm.apellidos} onChange={handleTeacherChange} required maxLength={100} />
                            </label>
                            <label className="form-full">
                              Documento de identidad *
                              <input name="documentoIdentidad" value={teacherForm.documentoIdentidad} onChange={handleTeacherChange} required maxLength={30} />
                            </label>
                            <label className="form-full">
                              Correo electrónico *
                              <input type="email" name="correo" value={teacherForm.correo} onChange={handleTeacherChange} required maxLength={150} />
                            </label>
                            <label>
                              Teléfono
                              <input name="telefono" value={teacherForm.telefono} onChange={handleTeacherChange} maxLength={30} />
                            </label>
                            <label>
                              Especialidad
                              <input name="especialidad" value={teacherForm.especialidad} onChange={handleTeacherChange} maxLength={120} />
                            </label>
                            <label className="form-full">
                              Fecha de contratación
                              <input type="date" name="fechaContratacion" value={teacherForm.fechaContratacion} onChange={handleTeacherChange} />
                            </label>
                          </div>

                          {teacherFormError && (
                            <p className="student-form-error">{teacherFormError}</p>
                          )}
                          {teacherMessage && (
                            <p className="student-form-success">{teacherMessage}</p>
                          )}

                          <div className="student-form-actions">
                            <button
                              type="button"
                              className="student-cancel-button"
                              onClick={() => setShowTeacherModal(false)}
                              disabled={savingTeacher}
                            >
                              Cancelar
                            </button>
                            <button type="submit" className="module-action" disabled={savingTeacher}>
                              {savingTeacher
                                ? 'Guardando...'
                                : editingTeacher
                                  ? 'Guardar cambios'
                                  : 'Registrar docente'}
                            </button>
                          </div>
                        </form>
                      </div>
                    </div>
                  )}
                </>
              ) : activePage === 'Horarios' ? (
                <>
                  <div className="module-panel students-panel">
                    <div className="module-panel-heading">
                      <div>
                        <span className="section-kicker">GESTIÓN ACADÉMICA</span>
                        <h2>Secciones académicas</h2>
                        <p>Administra las secciones disponibles por asignatura, período y recinto.</p>
                      </div>
                      <button
                        type="button"
                        className="module-action"
                        onClick={() => {
                          setEditingSection(null);
                          setSectionForm(emptySectionForm);
                          setSectionMessage('');
                          setSectionFormError('');
                          setShowSectionModal(true);
                        }}
                      >
                        + Nueva sección
                      </button>
                      <label className="students-search">
                        <Search size={17} />
                        <input
                          type="text"
                          placeholder="Buscar sección..."
                          value={sectionSearch}
                          onChange={(e) => setSectionSearch(e.target.value)}
                        />
                      </label>
                    </div>

                    {sectionMessage && (
                      <p className="student-form-success">{sectionMessage}</p>
                    )}
                    {loadingSections ? (
                      <div className="students-message">Cargando secciones...</div>
                    ) : sectionsError ? (
                      <div className="students-message students-error">{sectionsError}</div>
                    ) : filteredSections.length === 0 ? (
                      <div className="students-message">No se encontraron secciones.</div>
                    ) : (
                      <div className="students-table-wrapper">
                        <table className="students-table">
                          <thead>
                            <tr>
                              <th>ID</th>
                              <th>Código</th>
                              <th>Asignatura</th>
                              <th>Período</th>
                              <th>Recinto</th>
                              <th>Capacidad</th>
                              <th>Modalidad</th>
                              <th>Estado</th>
                              <th>Acciones</th>
                            </tr>
                          </thead>
                          <tbody>
                            {filteredSections.map((section) => (
                              <tr key={section.idSeccion}>
                                <td>#{section.idSeccion}</td>
                                <td><strong>{section.codigoSeccion}</strong></td>
                                <td>#{section.idAsignatura}</td>
                                <td>#{section.idPeriodo}</td>
                                <td>#{section.idRecinto}</td>
                                <td>{section.capacidad}</td>
                                <td>{section.modalidad}</td>
                                <td>
                                  <button
                                    type="button"
                                    className={`student-status-toggle ${
                                      section.estado === 'Activo' ? 'is-active' : 'is-inactive'
                                    }`}
                                    onClick={() => handleSectionStatus(section)}
                                    title="Cambiar estado de la sección"
                                  >
                                    {section.estado}
                                  </button>
                                </td>
                                <td>
                                  <button
                                    type="button"
                                    className="table-action-btn"
                                    onClick={() => openEditSection(section)}
                                    aria-label={`Editar sección ${section.codigoSeccion}`}
                                  >
                                    <Pencil size={16} />
                                  </button>
                                </td>
                              </tr>
                            ))}
                          </tbody>
                        </table>
                      </div>
                    )}
                  </div>

                  {showSectionModal && (
                    <div
                      className="student-modal-overlay"
                      onMouseDown={(e) => {
                        if (e.target === e.currentTarget && !savingSection) {
                          setShowSectionModal(false);
                        }
                      }}
                    >
                      <div className="student-modal">
                        <div className="student-modal-header">
                          <div>
                            <span className="section-kicker">GESTIÓN ACADÉMICA</span>
                            <h2>{editingSection ? 'Editar sección' : 'Nueva sección'}</h2>
                            <p>Completa los datos de la sección académica.</p>
                          </div>
                          <button
                            type="button"
                            className="student-modal-close"
                            onClick={() => setShowSectionModal(false)}
                            disabled={savingSection}
                            aria-label="Cerrar"
                          >
                            <X size={20} />
                          </button>
                        </div>

                        <form onSubmit={handleSectionSubmit}>
                          <div className="student-form-grid">
                            <label>
                              ID de asignatura *
                              <input
                                type="number"
                                name="idAsignatura"
                                min="1"
                                value={sectionForm.idAsignatura}
                                onChange={handleSectionChange}
                                required
                              />
                            </label>
                            <label>
                              ID de período *
                              <input
                                type="number"
                                name="idPeriodo"
                                min="1"
                                value={sectionForm.idPeriodo}
                                onChange={handleSectionChange}
                                required
                              />
                            </label>
                            <label>
                              ID de recinto *
                              <input
                                type="number"
                                name="idRecinto"
                                min="1"
                                value={sectionForm.idRecinto}
                                onChange={handleSectionChange}
                                required
                              />
                            </label>
                            <label>
                              Código de sección *
                              <input
                                name="codigoSeccion"
                                value={sectionForm.codigoSeccion}
                                onChange={handleSectionChange}
                                required
                                maxLength={30}
                                placeholder="Ej. MAT-101-01"
                              />
                            </label>
                            <label>
                              Capacidad *
                              <input
                                type="number"
                                name="capacidad"
                                min="1"
                                value={sectionForm.capacidad}
                                onChange={handleSectionChange}
                                required
                              />
                            </label>
                            <label>
                              Modalidad *
                              <select
                                name="modalidad"
                                value={sectionForm.modalidad}
                                onChange={handleSectionChange}
                                required
                              >
                                <option value="Presencial">Presencial</option>
                                <option value="Semipresencial">Semipresencial</option>
                              </select>
                            </label>
                          </div>

                          {sectionFormError && (
                            <p className="student-form-error">{sectionFormError}</p>
                          )}
                          {sectionMessage && (
                            <p className="student-form-success">{sectionMessage}</p>
                          )}

                          <div className="student-form-actions">
                            <button
                              type="button"
                              className="student-cancel-button"
                              onClick={() => setShowSectionModal(false)}
                              disabled={savingSection}
                            >
                              Cancelar
                            </button>
                            <button
                              type="submit"
                              className="module-action"
                              disabled={savingSection}
                            >
                              {savingSection
                                ? 'Guardando...'
                                : editingSection
                                  ? 'Guardar cambios'
                                  : 'Registrar sección'}
                            </button>
                          </div>
                        </form>
                      </div>
                    </div>
                  )}
                </>
              ) : activePage === 'Recintos' ? (
                <>
                  <div className="module-panel students-panel">
                    <div className="module-panel-heading">
                      <div>
                        <span className="section-kicker">GESTIÓN INSTITUCIONAL</span>
                        <h2>Recintos universitarios</h2>
                        <p>Administra las sedes, sus datos de contacto y ubicación.</p>
                      </div>
                      <button
                        type="button"
                        className="module-action"
                        onClick={() => {
                          setEditingCampus(null);
                          setCampusForm(emptyCampusForm);
                          setCampusMessage('');
                          setCampusFormError('');
                          setShowCampusModal(true);
                        }}
                      >
                        + Nuevo recinto
                      </button>
                      <label className="students-search">
                        <Search size={17} />
                        <input
                          type="text"
                          placeholder="Buscar recinto..."
                          value={campusSearch}
                          onChange={(e) => setCampusSearch(e.target.value)}
                        />
                      </label>
                    </div>

                    {campusMessage && <p className="student-form-success">{campusMessage}</p>}
                    {loadingCampuses ? (
                      <div className="students-message">Cargando recintos...</div>
                    ) : campusesError ? (
                      <div className="students-message students-error">{campusesError}</div>
                    ) : filteredCampuses.length === 0 ? (
                      <div className="students-message">No se encontraron recintos.</div>
                    ) : (
                      <div className="students-table-wrapper">
                        <table className="students-table">
                          <thead>
                            <tr>
                              <th>ID</th>
                              <th>Nombre</th>
                              <th>Ciudad</th>
                              <th>Dirección</th>
                              <th>Teléfono</th>
                              <th>Coordenadas</th>
                              <th>Estado</th>
                              <th>Acciones</th>
                            </tr>
                          </thead>
                          <tbody>
                            {filteredCampuses.map((campus) => (
                              <tr key={campus.idRecinto}>
                                <td>#{campus.idRecinto}</td>
                                <td><strong>{campus.nombre}</strong></td>
                                <td>{campus.ciudad}</td>
                                <td>{campus.direccion}</td>
                                <td>{campus.telefono || '—'}</td>
                                <td>
                                  {campus.latitud != null && campus.longitud != null
                                    ? `${campus.latitud}, ${campus.longitud}`
                                    : 'Sin coordenadas'}
                                </td>
                                <td>
                                  <button
                                    type="button"
                                    className={`student-status-toggle ${
                                      campus.estado === 'Activo' ? 'is-active' : 'is-inactive'
                                    }`}
                                    onClick={() => handleCampusStatus(campus)}
                                    title="Cambiar estado del recinto"
                                  >
                                    {campus.estado}
                                  </button>
                                </td>
                                <td>
                                  <button
                                    type="button"
                                    className="table-action-btn"
                                    onClick={() => openEditCampus(campus)}
                                    aria-label={`Editar recinto ${campus.nombre}`}
                                  >
                                    <Pencil size={16} />
                                  </button>
                                </td>
                              </tr>
                            ))}
                          </tbody>
                        </table>
                      </div>
                    )}
                  </div>

                  {showCampusModal && (
                    <div
                      className="student-modal-overlay"
                      onMouseDown={(e) => {
                        if (e.target === e.currentTarget && !savingCampus) {
                          setShowCampusModal(false);
                        }
                      }}
                    >
                      <div className="student-modal">
                        <div className="student-modal-header">
                          <div>
                            <span className="section-kicker">GESTIÓN INSTITUCIONAL</span>
                            <h2>{editingCampus ? 'Editar recinto' : 'Nuevo recinto'}</h2>
                            <p>Completa la información de la sede universitaria.</p>
                          </div>
                          <button
                            type="button"
                            className="student-modal-close"
                            onClick={() => setShowCampusModal(false)}
                            disabled={savingCampus}
                            aria-label="Cerrar"
                          >
                            <X size={20} />
                          </button>
                        </div>

                        <form onSubmit={handleCampusSubmit}>
                          <div className="student-form-grid">
                            <label>
                              Nombre del recinto *
                              <input
                                name="nombre"
                                value={campusForm.nombre}
                                onChange={handleCampusChange}
                                required
                                maxLength={100}
                              />
                            </label>
                            <label>
                              Ciudad *
                              <input
                                name="ciudad"
                                value={campusForm.ciudad}
                                onChange={handleCampusChange}
                                required
                                maxLength={100}
                              />
                            </label>
                            <label className="form-full">
                              Dirección *
                              <input
                                name="direccion"
                                value={campusForm.direccion}
                                onChange={handleCampusChange}
                                required
                                maxLength={255}
                              />
                            </label>
                            <label>
                              Teléfono
                              <input
                                name="telefono"
                                value={campusForm.telefono}
                                onChange={handleCampusChange}
                                maxLength={20}
                              />
                            </label>
                            <label>
                              Latitud
                              <input
                                type="number"
                                name="latitud"
                                value={campusForm.latitud}
                                onChange={handleCampusChange}
                                min="-90"
                                max="90"
                                step="any"
                                placeholder="-90 a 90"
                              />
                            </label>
                            <label>
                              Longitud
                              <input
                                type="number"
                                name="longitud"
                                value={campusForm.longitud}
                                onChange={handleCampusChange}
                                min="-180"
                                max="180"
                                step="any"
                                placeholder="-180 a 180"
                              />
                            </label>
                          </div>

                          {campusFormError && (
                            <p className="student-form-error">{campusFormError}</p>
                          )}
                          {campusMessage && (
                            <p className="student-form-success">{campusMessage}</p>
                          )}

                          <div className="student-form-actions">
                            <button
                              type="button"
                              className="student-cancel-button"
                              onClick={() => setShowCampusModal(false)}
                              disabled={savingCampus}
                            >
                              Cancelar
                            </button>
                            <button
                              type="submit"
                              className="module-action"
                              disabled={savingCampus}
                            >
                              {savingCampus
                                ? 'Guardando...'
                                : editingCampus
                                  ? 'Guardar cambios'
                                  : 'Registrar recinto'}
                            </button>
                          </div>
                        </form>
                      </div>
                    </div>
                  )}
                </>
              ) : (
                <div className="module-panel">
                  <div className="module-empty">
                    <h3>{activePage}</h3>
                    <p>
                      Este módulo tendrá sus propias herramientas y funcionalidades.
                    </p>
                  </div>
                </div>
              )}

              <footer className="page-footer">
                <span>© 2026 Universidad NOVA</span>
                <span>INNOVATION THROUGH KNOWLEDGE</span>
              </footer>
            </section>
          )}
        </div>
      </main>
    </div>
  );
}

function RoleDashboard({ user, onLogout }) {
  const esEstudiante = user.rol.toLowerCase() === 'estudiante';

  return (
    <div className="role-dashboard">
      <header className="role-header">
        <div className="brand">
          <div className="brand-symbol">N</div>
          <div className="brand-copy">
            <strong>NOVA</strong>
            <span>UNIVERSITY SYSTEM</span>
          </div>
        </div>

        <button className="role-logout" onClick={onLogout}>
          Cerrar sesión
        </button>
      </header>

      <main className="role-content">
        <span className="section-kicker">PORTAL INSTITUCIONAL</span>
        <h1>¡Bienvenido, {user.nombre_usuario}!</h1>
        <p>
          {esEstudiante
            ? 'Desde aquí podrás consultar tu información académica.'
            : 'Desde aquí podrás acceder a tus herramientas docentes.'}
        </p>

        <div className="role-cards">
          <article>
            <h3>Mi perfil</h3>
            <p>{user.correo}</p>
          </article>

          <article>
            <h3>Mi rol</h3>
            <p>{user.rol}</p>
          </article>

          <article>
            <h3>Mis permisos</h3>
            <p>{(user.permisos || []).join(', ') || 'Sin permisos asignados'}</p>
          </article>
        </div>
      </main>
    </div>
  );
}

function App() {
  const [user, setUser] = useState(() => {
    try {
      return JSON.parse(localStorage.getItem('nova_user')) || null;
    } catch {
      return null;
    }
  });

  const handleLogin = (data) => {
    localStorage.setItem('nova_token', data.token);
    localStorage.setItem('nova_user', JSON.stringify(data));
    setUser(data);
  };

  const handleLogout = () => {
    localStorage.removeItem('nova_token');
    localStorage.removeItem('nova_user');
    setUser(null);
  };

  if (!user) {
    return <Login onLogin={handleLogin} />;
  }

  const rol = (user.rol || '').toLowerCase();

  if (rol === 'administrador' || rol === 'estudiante' || rol === 'docente') {
    return <AdminDashboard user={user} onLogout={handleLogout} />;
  }

  return (
    <main className="login-page">
      <section className="login-card">
        <h2>Rol no reconocido</h2>
        <p>Tu cuenta no tiene un rol válido para acceder al portal.</p>
        <button onClick={handleLogout}>Volver al inicio</button>
      </section>
    </main>
  );
}

export default App;