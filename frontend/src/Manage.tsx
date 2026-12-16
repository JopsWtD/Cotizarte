import { useState } from 'react';
import AdminDashboard from './admin/AdminDashboard';
import { api, base, Form, report, session, useData, type Row } from './shared';
export function Editor({ path, title, fields, choices = {}, link }: {
    path: string;
    title: string;
    fields: string;
    choices?: Record<string, Row[]>;
    link?: (r: Row) => React.ReactNode;
}) {
    const rows: Row[] = useData(path) || [];
    const [edit, set] = useState<Row>({});
    const remove = path.endsWith('/categories') || path.endsWith('/addresses');
    return <section><h1>{title}</h1>
 <div className="grid">{rows.map(r => <article key={r.id}>
 <h3>{r.name || r.rawAddress}</h3>{r.description || r.alias}
 <p>{link?.(r)}</p>
 <button onClick={() => set(r)}>Editar</button>
 <button onClick={() => {
                if (remove && !confirm('¿Eliminar este registro?'))
                    return;
                api(path + '/' + r.id + (remove ? '' : r.active ? '/deactivate' : '/activate'), remove ? 'DELETE' : 'PATCH').then(() => location.reload()).catch(report);
            }}>{remove ? 'Eliminar' : r.active ? 'Desactivar' : 'Activar'}</button>
 </article>)}</div>
 <h2>{edit.id ? 'Editar ' + (edit.name || edit.rawAddress) : 'Nuevo registro'}</h2>
 {edit.id && <button onClick={() => set({})}>Cancelar edición</button>}
 <Form key={edit.id || 0} initial={edit} fields={fields} choices={choices} submit={async (body) => {
            await api(path + (edit.id ? '/' + edit.id : ''), edit.id ? 'PUT' : 'POST', body);
            location.reload();
        }}/></section>;
}
const sections: Record<string, string[]> = {
    categories: ['Categorías', 'name'], sizes: ['Tamaños', 'name weight'], products: ['Productos', 'name categoryId description? imageUrl?'], variants: ['Variantes', 'name recipeId sizeId? weight units price']
};
export function Manage({ route, logout }: {
    route: string[];
    logout: () => void;
}) {
    const [, id, page, product] = route;
    const root = 'bakeries/' + id;
    const shop = useData(id ? root : '');
    const categoryId = useData(page === 'products' ? root + '/categories' : '');
    const recipeId = useData(page === 'variants' ? root + '/recipes?active=true' : '');
    const sizeId = useData(page === 'variants' ? root + '/sizes?active=true' : '');
    if (!id)
        return <Editor path="bakeries" title="Mis reposterías" fields="name phone address? logo? description?" link={r => <a href={'#admin/' + r.id}>Administrar →</a>}/>;
    if (!shop)
        return <p>Consulta la repostería desde <a href="#admin">Mis reposterías</a>.</p>;
    const links = <nav><a href="#admin">Mis reposterías</a><a href={'#admin/' + id}>Operaciones</a>
 {['categories', 'sizes', 'products'].map(k => <a key={k} href={'#admin/' + id + '/' + k}>{sections[k][0]}</a>)}</nav>;
    if (!sections[page])
        return <AdminDashboard bakeryId={shop.id} bakeryName={shop.name} apiBaseUrl={base} token={session().token} onLogout={logout} catalogLinks={links}/>;
    return <>{links}<Editor path={root + (page === 'variants' ? '/products/' + product : '') + '/' + page} title={shop.name + ' · ' + sections[page][0]} fields={sections[page][1]} choices={{ categoryId, recipeId, sizeId }} link={page === 'products' ? r => <a href={'#admin/' + id + '/variants/' + r.id}>Variantes →</a> : undefined}/></>;
}
