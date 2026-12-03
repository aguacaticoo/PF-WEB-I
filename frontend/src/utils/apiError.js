
export async function obtenerMensajeError(response, mensajePorDefecto = 'Ocurrió un error inesperado.') {
  try {
    const contenido = await response.text();

    if (!contenido) {
      return mensajePorDefecto;
    }

    try {
      const datos = JSON.parse(contenido);

      return datos.message
        || datos.mensaje
        || datos.error
        || mensajePorDefecto;

    } catch {
      return contenido;
    }

  } catch {
    return mensajePorDefecto;
  }
}

export function obtenerMensajeConexion(error) {
  if (error instanceof TypeError) {
    return 'No se pudo conectar con el servidor. Comprueba que el servicio esté iniciado.';
  }

  return error.message || 'Ocurrió un error inesperado.';
}
