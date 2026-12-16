import { useState, useEffect } from 'react';
export type Row = Record<string, any>;
export const base = (import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080').replace(/\/$/, '');
export const session = () => JSON.parse(sessionStorage.session || 'null');
export const go = (path: string) => { location.hash = path; };
export const money = (n: number) => n.toLocaleString('es-CO', { style: 'currency', currency: 'COP' });
export function report(error: Error) { alert(error.message); }
export async function api(path: string, method = 'GET', body?: Row) {
    const token = session()?.token;
    const res = await fetch(base + '/api/' + path, { method, headers: {
            ...(body ? { 'Content-Type': 'application/json' } : {}),
            ...(token && !path.startsWith('auth/') ? { Authorization: 'Bearer ' + token } : {})
        }, body: JSON.stringify(body) });
    if (res.status === 401 && token)
        window.dispatchEvent(new Event('expired'));
    const json = await res.json().catch(() => null);
    if (!res.ok)
        throw Error(res.status === 403 ? 'No tienes permisos para esta operación' : json?.message || 'Error ' + res.status);
    return json?.data;
}
async function load(path: string) {
    const rows: Row[] = [];
    for (let page = 0;; page++) {
        const result = await api(path + (path.includes('?') ? '&' : '?') + 'size=100&page=' + page);
        if (!Array.isArray(result?.content))
            return result;
        rows.push(...result.content);
        if (result.last || page + 1 >= result.totalPages || !result.content.length)
            return rows;
    }
}
export function useData(path: string) {
    const [state, set] = useState<{
        path: string;
        value: any;
    }>();
    useEffect(() => {
        let active = true;
        if (path)
            load(path).then(value => { if (active)
                set({ path, value }); }).catch(e => { if (active)
                report(e); });
        return () => { active = false; };
    }, [path]);
    return path && state?.path === path ? state.value : undefined;
}
const labels: Record<string, string> = {
    email: 'Correo', password: 'Contraseña', firstName: 'Nombre', middleName: 'Segundo nombre', surname: 'Apellido', secondSurname: 'Segundo apellido', phone: 'Teléfono', name: 'Nombre', logo: 'URL del logo', address: 'Dirección', description: 'Descripción', imageUrl: 'URL de imagen', categoryId: 'Categoría', recipeId: 'Receta activa', sizeId: 'Tamaño', weight: 'Peso en gramos', price: 'Precio en COP', units: 'Unidades', rawAddress: 'Dirección completa', alias: 'Alias', landmark: 'Referencia', addressId: 'Dirección', availabilitySlotId: 'Horario', currentPassword: 'Contraseña actual', newPassword: 'Nueva contraseña'
};
export const personal = 'firstName middleName? surname secondSurname? phone email';
export function Form({ fields, initial = {}, choices = {}, submit, label = 'Guardar' }: {
    fields: string;
    initial?: Row;
    choices?: Record<string, Row[]>;
    submit: (body: Row) => Promise<unknown>;
    label?: string;
}) {
    const [busy, set] = useState(false);
    const [size, select] = useState(initial.sizeId || '');
    return <form onSubmit={async (e) => {
            e.preventDefault();
            const body: Row = {};
            new FormData(e.currentTarget).forEach((v, k) => body[k] = v === '' ? null : /Id$|^(units|weight|price)$/.test(k) ? Number(v) : v);
            set(true);
            try {
                await submit(body);
            }
            catch (err) {
                report(err as Error);
            }
            finally {
                set(false);
            }
        }}>
 {fields.split(' ').map(field => {
            const k = field.replace('?', '');
            if (k === 'weight' && size)
                return null;
            const props = { name: k, required: !field.endsWith('?'), defaultValue: initial[k] ?? '' };
            const type = /password/i.test(k) ? 'password' : k === 'email' ? 'email' : /^(weight|price|units)$/.test(k) ? 'number' : 'text';
            return <label key={k}>{labels[k]}{props.required ? ' *' : ''}
 {k.endsWith('Id') ? <select {...props} onChange={e => { if (k === 'sizeId')
                    select(e.target.value); }}>
 <option value="">{k === 'sizeId' ? 'Peso directo' : 'Seleccionar'}</option>
 {choices[k]?.map(r => <option key={r.id} value={r.id}>{r.name}</option>)}</select> :
                    <input {...props} type={type} minLength={type === 'password' ? 8 : undefined} min={k === 'units' ? 1 : 0.01} step={k === 'units' ? 1 : 0.01}/>}</label>;
        })}
 <button disabled={busy}>{busy ? 'Enviando…' : label}</button></form>;
}
