/** Tipos de la API REST del backend (com.kceno). Las fechas llegan como texto ISO. */

export interface Usuario {
  id: number;
  email: string;
  nombre: string;
  createdAt: string;
}

export interface AuthResponse {
  token: string;
  tipo: string;
  expiraEn: string;
  usuario: Usuario;
}

export type TipoUbicacion = 'DESPENSA' | 'NEVERA' | 'CONGELADOR' | 'OTRO';

export interface Ubicacion {
  id: number;
  nombre: string;
  tipo: TipoUbicacion;
}

export type TipoUnidad = 'MASA' | 'VOLUMEN' | 'UNIDAD';

export interface Unidad {
  id: number;
  codigo: string;
  nombre: string;
  tipo: TipoUnidad;
}

export interface Categoria {
  id: number;
  nombre: string;
  icono: string | null;
}

export interface Producto {
  id: number;
  nombre: string;
  categoria: Categoria | null;
  unidadDefecto: Unidad | null;
  codigoBarras: string | null;
  propio: boolean;
}

export interface Existencia {
  id: number;
  producto: Producto;
  cantidad: number;
  unidad: Unidad;
  ubicacion: Ubicacion | null;
  fechaCaducidad: string | null;
  fechaCompra: string | null;
  abierto: boolean;
  notas: string | null;
  createdAt: string;
  updatedAt: string;
}

/** Hace falta productoId o nombreProducto. */
export interface ExistenciaRequest {
  productoId?: number | null;
  nombreProducto?: string | null;
  categoriaId?: number | null;
  cantidad: number;
  unidadId?: number | null;
  ubicacionId?: number | null;
  fechaCaducidad?: string | null;
  fechaCompra?: string | null;
  abierto?: boolean;
  notas?: string | null;
}

export interface FiltroExistencias {
  ubicacionId?: number | null;
  tipoUbicacion?: TipoUbicacion | null;
  caducaAntesDe?: string | null;
  q?: string | null;
}

export type EstadoListaCompra = 'ACTIVA' | 'COMPLETADA' | 'ARCHIVADA';
export type OrigenItem = 'MANUAL' | 'RECOMENDACION' | 'STOCK_BAJO';

export interface ItemLista {
  id: number;
  nombre: string;
  producto: Producto | null;
  cantidad: number | null;
  unidad: Unidad | null;
  comprado: boolean;
  origen: OrigenItem;
  recomendacionId: number | null;
  createdAt: string;
  updatedAt: string;
}

export interface ListaCompra {
  id: number;
  nombre: string;
  estado: EstadoListaCompra;
  totalItems: number;
  itemsComprados: number;
  /** Primero lo que falta por comprar y después lo comprado. */
  items: ItemLista[];
  completadaAt: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface ListaCompraRequest {
  nombre: string;
  estado?: EstadoListaCompra;
}

/** Hace falta productoId o nombre. */
export interface ItemListaRequest {
  productoId?: number | null;
  nombre?: string | null;
  cantidad?: number | null;
  unidadId?: number | null;
  comprado?: boolean;
}

export interface PasarADespensaRequest {
  ubicacionId?: number | null;
  items?: { itemId: number; ubicacionId?: number | null; fechaCaducidad?: string | null }[];
}

export interface PasarADespensaResponse {
  lista: ListaCompra;
  existencias: Existencia[];
}

export const TIPOS_UBICACION: { valor: TipoUbicacion; nombre: string; icono: string }[] = [
  { valor: 'DESPENSA', nombre: 'Despensa', icono: '🥫' },
  { valor: 'NEVERA', nombre: 'Nevera', icono: '🧊' },
  { valor: 'CONGELADOR', nombre: 'Congelador', icono: '❄️' },
  { valor: 'OTRO', nombre: 'Otro', icono: '📦' },
];

export function iconoUbicacion(tipo: TipoUbicacion | undefined | null): string {
  return TIPOS_UBICACION.find((t) => t.valor === tipo)?.icono ?? '📦';
}
