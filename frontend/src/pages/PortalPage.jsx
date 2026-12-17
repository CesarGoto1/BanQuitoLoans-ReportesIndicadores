import { useState } from 'react'
import { MorosidadPagina, ComposicionCarteraPagina, ProvisionesPagina, SaludCarteraPagina, RollRatePagina } from './ReportesCarteraPagina.jsx'

const SECCIONES = [
  { id: 'morosidad', etiqueta: 'Morosidad', pagina: MorosidadPagina },
  { id: 'composicion', etiqueta: 'Composición de cartera', pagina: ComposicionCarteraPagina },
  { id: 'provisiones', etiqueta: 'Provisiones', pagina: ProvisionesPagina },
  { id: 'salud', etiqueta: 'Salud de cartera', pagina: SaludCarteraPagina },
  { id: 'roll-rate', etiqueta: 'Roll-Rate', pagina: RollRatePagina },
]

export default function PortalPage({ analista, onSalir }) {
  const [seccionId, setSeccionId] = useState(SECCIONES[0].id)
  const Pagina = SECCIONES.find((seccion) => seccion.id === seccionId).pagina

  return (
    <>
      <header className="bq-cabecera">
        <div className="bq-marca">
          <img className="bq-logo" src="/logo-bq.png" alt="BanQuito" />
          <span className="bq-marca-nombre">BanQuito</span>
          <span className="bq-marca-app">Reportes e indicadores</span>
        </div>
        <div className="bq-cabecera-usuario">
          <span>{analista.nombre}</span>
          <button type="button" className="bq-btn bq-btn-secundario bq-btn-sm" onClick={onSalir}>
            Cerrar sesión
          </button>
        </div>
      </header>
      <nav className="bq-menu">
        {SECCIONES.map((seccion) => (
          <button
            key={seccion.id}
            type="button"
            className="bq-menu-item"
            aria-current={seccion.id === seccionId ? 'page' : undefined}
            onClick={() => setSeccionId(seccion.id)}
          >
            {seccion.etiqueta}
          </button>
        ))}
      </nav>
      <main className="bq-portal-contenido">
        <Pagina />
      </main>
    </>
  )
}
