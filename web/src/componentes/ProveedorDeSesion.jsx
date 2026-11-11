import { useEffect, useMemo, useState } from 'react'
import { cuandoVenzaLaSesion, guardarToken, pedir, tokenGuardado } from '../api.js'
import { SesionContext } from '../sesion.js'

export default function ProveedorDeSesion({ children }) {
  const [usuario, setUsuario] = useState(null)
  const [cargando, setCargando] = useState(() => Boolean(tokenGuardado()))

  useEffect(() => {
    cuandoVenzaLaSesion(() => setUsuario(null))
    if (!tokenGuardado()) return
    pedir('/api/cuentas/yo')
      .then(setUsuario)
      .catch(() => setUsuario(null))
      .finally(() => setCargando(false))
  }, [])

  const sesion = useMemo(
    () => ({
      usuario,
      cargando,
      abrir(datos) {
        guardarToken(datos.token)
        setUsuario(datos.usuario)
      },
      // Vuelve a pedir los datos de la cuenta, por ejemplo después de activar el perfil de organizador
      async actualizar() {
        setUsuario(await pedir('/api/cuentas/yo'))
      },
      // RF-07: el servidor no guarda sesiones, así que cerrar la sesión es descartar el token
      cerrar() {
        guardarToken(null)
        setUsuario(null)
      },
    }),
    [usuario, cargando],
  )

  return <SesionContext.Provider value={sesion}>{children}</SesionContext.Provider>
}
