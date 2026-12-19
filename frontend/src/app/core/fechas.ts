/** Fecha local en formato AAAA-MM-DD, el que usa la API para las fechas sin hora. */
export function fechaISO(fecha: Date = new Date()): string {
  const mes = String(fecha.getMonth() + 1).padStart(2, '0');
  const dia = String(fecha.getDate()).padStart(2, '0');
  return `${fecha.getFullYear()}-${mes}-${dia}`;
}

export function sumarDias(dias: number, desde: Date = new Date()): Date {
  const fecha = new Date(desde.getFullYear(), desde.getMonth(), desde.getDate());
  fecha.setDate(fecha.getDate() + dias);
  return fecha;
}

/** Días que faltan desde hoy hasta una fecha AAAA-MM-DD; negativo si ya pasó. */
export function diasHasta(fechaIso: string, hoy: Date = new Date()): number {
  const [anio, mes, dia] = fechaIso.split('-').map(Number);
  const objetivo = Date.UTC(anio, mes - 1, dia);
  const inicio = Date.UTC(hoy.getFullYear(), hoy.getMonth(), hoy.getDate());
  return Math.round((objetivo - inicio) / 86_400_000);
}

export type EstadoCaducidad = 'caducado' | 'hoy' | 'pronto' | 'ok';

/** "pronto" son los próximos 3 días. */
export function estadoCaducidad(
  fechaIso: string | null,
  hoy: Date = new Date(),
): EstadoCaducidad | null {
  if (!fechaIso) {
    return null;
  }
  const dias = diasHasta(fechaIso, hoy);
  if (dias < 0) return 'caducado';
  if (dias === 0) return 'hoy';
  if (dias <= 3) return 'pronto';
  return 'ok';
}
