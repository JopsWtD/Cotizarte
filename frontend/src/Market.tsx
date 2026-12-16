import {append, checkoutItems, type Line} from './cart';
import { useState } from 'react';
import { api, Form, go, money, report, session, useData, type Row } from './shared';
export function cart(): Line[] { return JSON.parse(sessionStorage.cart || '[]'); }
function save(rows: Line[]) {
    sessionStorage.cart = JSON.stringify(rows);
    window.dispatchEvent(new Event('cart'));
}
function add(product: Row, v: Row) {
    let rows = cart();
    if (rows.length && rows[0].bakeryId !== product.bakeryId) {
        if (!confirm('El pedido solo admite una repostería. ¿Reemplazar el carrito?'))
            return;
        rows = [];
    }
    save(append(rows, {
        bakeryId: product.bakeryId, productVariantId: v.id,
        name: product.name + ' · ' + v.name, quantity: 1, price: v.price
    }));
    go('cart');
}
function Photo({ src }: {
    src: string;
}) {
    const [broken, set] = useState(false);
    return src && !broken ? <img alt="" src={src} onError={() => set(true)}/> : <div className="photo">🧁</div>;
}
export function Market({ route }: {
    route: string[];
}) {
    const [page, id] = route;
    const detail = page === 'product';
    const shop = page === 'shop';
    const root = 'catalog/bakeries';
    const [term, search] = useState('');
    const [category, choose] = useState('');
    const bakery = useData(shop ? root + '/' + id : '');
    const categories = useData(shop ? root + '/' + id + '/categories' : '');
    const data = useData(detail ? 'catalog/products/' + id : (shop ? root + '/' + id + '/products' : root) + '?name=' + encodeURIComponent(term) + (category ? '&categoryId=' + category : ''));
    if (detail) {
        if (!data)
            return <p>Cargando producto…</p>;
        const p = data.product;
        return <section><a href={'#shop/' + p.bakeryId}>← Volver al catálogo</a><h1>{p.name}</h1><Photo src={p.imageUrl}/><p>{p.description}</p>
 {!data.variants.length && 'Sin presentaciones disponibles'}
 {data.variants.map((v: Row) => <article key={v.id}><b>{v.name}</b> · {v.units} ud. {v.weight && v.weight + ' g'} · {money(v.price)}
 {session()?.user.role !== 'BAKERY_ADMIN' && <button onClick={() => add(p, v)}>Añadir al carrito</button>}</article>)}</section>;
    }
    return <section><h1>{shop ? bakery?.name : 'Reposterías'}</h1><p>{shop ? bakery?.description : 'Encuentra tu próximo postre y elige el horario de entrega.'}</p>
 <input type="search" placeholder={shop ? 'Buscar productos' : 'Buscar reposterías'} value={term} onChange={e => search(e.target.value)}/>
 {shop && <select aria-label="Categoría" onChange={e => choose(e.target.value)}><option value="">Todas las categorías</option>{categories?.map((r: Row) => <option key={r.id} value={r.id}>{r.name}</option>)}</select>}
 <div className="grid">{data?.map((r: Row) => <a key={r.id} href={(shop ? '#product/' : '#shop/') + r.id}><article><Photo src={r.imageUrl || r.logo}/><h2>{r.name}</h2><p>{r.description}</p>{shop ? 'Ver presentaciones →' : 'Explorar catálogo →'}</article></a>)}</div>
 {!data ? 'Buscando…' : !data.length && 'Sin resultados'}</section>;
}
export function Cart() {
    const rows = cart();
    const root = 'bakeries/' + rows[0]?.bakeryId;
    const enabled = session() && rows.length;
    const addresses = useData(enabled ? 'customers/me/addresses' : '');
    const slots = useData(enabled ? root + '/availability-slots?status=AVAILABLE' : '')?.filter((s: Row) => Date.parse(s.startDatetime) > Date.now());
    if (!rows.length)
        return <section>Tu carrito está vacío. <a href="#market">Explorar</a></section>;
    return <section><h1>Tu carrito</h1>{rows.map(r => <article key={r.productVariantId}>{r.name}
 <button onClick={() => { r.quantity--; save(rows.filter(i => i.quantity)); }}>−</button>{r.quantity}
 <button disabled={r.quantity >= 1000} onClick={() => { r.quantity++; save(rows); }}>+</button>{money(r.quantity * r.price)}</article>)}
 <h2>Estimado {money(rows.reduce((a, r) => a + r.quantity * r.price, 0))}</h2>
 {!enabled ? <a href="#login">Inicia sesión para pedir</a> : <>
 <a href="#addresses">Gestionar direcciones</a>
 {slots && !slots.length && <p>No hay horarios disponibles</p>}
 <Form fields="addressId availabilitySlotId" choices={{
                addressId: addresses?.map((r: Row) => ({ ...r, name: r.rawAddress })),
                availabilitySlotId: slots?.map((r: Row) => ({ ...r, name: r.startDatetime.replace('T', ' ') + ' — ' + r.endDatetime.replace('T', ' ') }))
            }} label="Confirmar pedido" submit={async (body) => {
                const order = await api(root + '/orders', 'POST', { ...body, items: checkoutItems(rows) });
                save([]);
                go('orders/' + order.id);
            }}/></>}</section>;
}
export function Orders({ id }: {
    id: string;
}) {
    const data = useData(id ? 'orders/' + id : 'orders?sort=id,desc');
    const invoice = useData(id ? 'orders/' + id + '/invoice' : '');
    if (!data)
        return <p>Cargando pedidos…</p>;
    if (!id)
        return <section><h1>Mis pedidos</h1>{!data.length && 'Aún no tienes pedidos.'}{data.map((o: Row) => <article key={o.id}><a href={'#orders/' + o.id}>Pedido #{o.id} · {o.status} · {money(o.totalAmount)} →</a></article>)}</section>;
    return <section><a href="#orders">← Pedidos</a><h1>Pedido #{id}</h1>{data.status} · {data.deliveryAddress}
 {data.details.map((r: Row) => <p key={r.id}>Variante #{r.productVariantId} · {r.finalWeight} g · {r.quantity} × {money(r.unitPrice)} = {money(r.subtotal)}</p>)}
 {data.status === 'PENDING' && invoice?.paymentStatus === 'PENDING' && <button onClick={() => { if (confirm('¿Cancelar pedido?'))
        api('bakeries/' + data.bakeryId + '/orders/' + id + '/status', 'PATCH', { status: 'CANCELLED' }).then(() => location.reload()).catch(report); }}>Cancelar pedido</button>}
 {invoice && <article><h2>Factura {invoice.invoiceNumber}</h2>{invoice.issuedAt} · {invoice.paymentStatus}
 {invoice.details.map((d: Row) => <p key={d.id}>{d.description} × {d.quantity} · {money(d.subtotal)}</p>)}
 <strong>Total {money(invoice.totalAmount)}</strong></article>}</section>;
}
