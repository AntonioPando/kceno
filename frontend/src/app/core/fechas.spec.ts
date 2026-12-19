import { diasHasta, estadoCaducidad, fechaISO, sumarDias } from './fechas';

describe('fechas', () => {
  const hoy = new Date(2026, 11, 19); // 19 dic 2026, hora local

  it('formatea en AAAA-MM-DD con la fecha local', () => {
    expect(fechaISO(hoy)).toBe('2026-12-19');
    expect(fechaISO(sumarDias(13, hoy))).toBe('2027-01-01');
  });

  it('cuenta los días hasta una fecha', () => {
    expect(diasHasta('2026-12-19', hoy)).toBe(0);
    expect(diasHasta('2026-12-22', hoy)).toBe(3);
    expect(diasHasta('2026-12-18', hoy)).toBe(-1);
  });

  it('clasifica la caducidad', () => {
    expect(estadoCaducidad(null, hoy)).toBeNull();
    expect(estadoCaducidad('2026-12-10', hoy)).toBe('caducado');
    expect(estadoCaducidad('2026-12-19', hoy)).toBe('hoy');
    expect(estadoCaducidad('2026-12-22', hoy)).toBe('pronto');
    expect(estadoCaducidad('2026-12-23', hoy)).toBe('ok');
  });
});
