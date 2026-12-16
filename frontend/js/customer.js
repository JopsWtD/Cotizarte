import { api } from './api.js'
import { el, link, listing, button, states, money, date } from './ui.js'
import { edit } from './forms.js'

export function addresses(parent) {
    const path = 'customers/me/addresses'
    const open = (row, refresh) => edit(parent, row.id ? 'Editar dirección' : 'Nueva dirección',
        path, 'rawAddress alias? landmark?', row, refresh)
    parent.append(el('h1', 'Mis direcciones'), button('Nueva dirección', () => open({}, reload)))
    const reload = listing(parent, path, (row, refresh) => el('article',
        el('h2', row.rawAddress), el('p', row.alias), el('p', row.landmark),
        button('Editar', () => open(row, refresh)), button('Eliminar', async () => {
            if (!confirm('¿Eliminar esta dirección?')) return
            await api(path + '/' + row.id, 'DELETE')
            await refresh()
        })))
}

const transitions = { PENDING: ['IN_PROGRESS', 'CANCELLED'], IN_PROGRESS: ['READY'], READY: ['COMPLETED'] }

export function orders(parent, id, bakeryId) {
    const root = bakeryId ? 'bakeries/' + bakeryId + '/orders' : 'orders'
    const route = bakeryId ? 'admin/' + bakeryId + '/orders' : 'orders'
    if (id) return detail(parent, id, route, bakeryId)
    parent.append(el('h1', bakeryId ? 'Pedidos y facturas' : 'Mis pedidos'))
    listing(parent, root, o => link(route + '/' + o.id, el('article',
        el('h2', 'Pedido #' + o.id), bakeryId ? 'Cliente #' + o.customerId : '',
        el('p', date(o.createdAt)), el('b', states[o.status] + ' · ' + money(o.totalAmount)),
        el('p', 'Ver detalle →'))), {}, 'id,desc')
}

async function detail(parent, id, route, bakeryId) {
    const order = await api('orders/' + id)
    if (bakeryId && String(order.bakeryId) !== bakeryId) throw Error('El pedido pertenece a otra repostería.')
    const path = 'bakeries/' + order.bakeryId + '/orders/' + id
    const panel = el('section', link(route, '← Pedidos'), el('h1', 'Pedido #' + id),
        el('b', states[order.status] + ' · ' + money(order.totalAmount)),
        el('p', order.deliveryAddress + ' · Franja #' + order.availabilitySlotId))
    for (const d of order.details) panel.append(el('p',
        'Variante #' + d.productVariantId + ' · ' + d.finalWeight + ' g · ' +
        d.quantity + ' × ' + money(d.unitPrice) + ' = ' + money(d.subtotal)))
    parent.replaceChildren(panel)
    const invoice = await api('orders/' + id + '/invoice')
    const next = bakeryId ? transitions[order.status] || [] :
        order.status === 'PENDING' && invoice.paymentStatus === 'PENDING' ? ['CANCELLED'] : []
    for (const status of next) {
        panel.append(button(status === 'CANCELLED' ? 'Cancelar pedido' : states[status], async () => {
            if (!confirm('¿Cambiar el pedido a ' + states[status] + '?')) return
            await api(path + '/status', 'PATCH', { status })
            await detail(parent, id, route, bakeryId)
        }))
    }
    const bill = el('article', el('h2', 'Factura ' + invoice.invoiceNumber),
        date(invoice.issuedAt) + ' · ' + states[invoice.paymentStatus])
    for (const d of invoice.details) bill.append(el('p', d.description + ' × ' + d.quantity + ' · ' + money(d.subtotal)))
    bill.append(el('h3', 'Total ' + money(invoice.totalAmount)))
    if (bakeryId && invoice.paymentStatus === 'PENDING') {
        bill.append(button('Registrar pago recibido', async () => {
            if (!confirm('¿Confirmar que recibiste el pago?')) return
            await api(path + '/invoice/pay', 'PATCH')
            await detail(parent, id, route, bakeryId)
        }))
    }
    panel.append(bill)
}
