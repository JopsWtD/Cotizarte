import { money, link, button, el, date } from './ui.js'
import { session, all, api } from './api.js'
import { form, options } from './forms.js'

export const cart = () => JSON.parse(sessionStorage.getItem('cart') || '[]')

function save(rows) {
    sessionStorage.setItem('cart', JSON.stringify(rows))
    window.dispatchEvent(new Event('cart'))
}

export function add(product, variant) {
    let rows = cart()
    if (rows.some(row => row.bakeryId !== product.bakeryId)) {
        if (!confirm('El pedido solo admite una repostería. ¿Reemplazar el carrito?')) return
        rows = []
    }
    const line = rows.find(row => row.productVariantId === variant.id)
    if (line) line.quantity = Math.min(1000, line.quantity + 1)
    else rows.push({
        bakeryId: product.bakeryId, productVariantId: variant.id,
        name: product.name + ' · ' + variant.name, quantity: 1, price: variant.price
    })
    save(rows)
    location.hash = 'cart'
}

export async function basket(parent) {
    let rows = cart()
    const itemsPanel = el('section')
    parent.append(el('h1', 'Tu carrito'), itemsPanel)
    function adjust(row, delta) {
        row.quantity += delta
        rows = rows.filter(item => item.quantity > 0)
        save(rows)
        draw()
    }
    function draw() {
        if (!rows.length) {
            parent.replaceChildren(el('h1', 'Tu carrito está vacío'), link('market', 'Explorar reposterías'))
            return
        }
        itemsPanel.replaceChildren()
        for (const row of rows) {
            const line = el('article', el('b', row.name), button('−', () => adjust(row, -1)),
                row.quantity, button('+', () => adjust(row, 1), row.quantity >= 1000),
                money(row.quantity * row.price))
            line.className = 'row'
            itemsPanel.append(line)
        }
        itemsPanel.append(el('h2', 'Estimado ' + money(rows.reduce((sum, r) => sum + r.quantity * r.price, 0))))
    }
    draw()
    if (!rows.length) return
    if (!session()) return parent.append(link('login', 'Inicia sesión para pedir'))
    parent.append(link('addresses', 'Gestionar direcciones'))
    const root = 'bakeries/' + rows[0].bakeryId
    const [addresses, available] = await Promise.all([
        all('customers/me/addresses'), all(root + '/availability-slots?status=AVAILABLE')
    ])
    if (!rows.length) return
    const slots = available.filter(slot => Date.parse(slot.startDatetime) > Date.now())
    if (!addresses.length) parent.append(el('p', 'Agrega una dirección para continuar.'))
    if (!slots.length) parent.append(el('p', 'No hay horarios disponibles'))
    if (!addresses.length || !slots.length) return
    parent.append(form('addressId availabilitySlotId', async body => {
        const items = rows.map(({ productVariantId, quantity }) => ({ productVariantId, quantity }))
        const controls = itemsPanel.querySelectorAll('button:not(:disabled)')
        controls.forEach(control => { control.disabled = true })
        let order
        try { order = await api(root + '/orders', 'POST', { ...body, items }) }
        finally { controls.forEach(control => { control.disabled = false }) }
        save([])
        location.hash = 'orders/' + order.id
    }, {}, {
        addressId: options(addresses.map(r => ({ id: r.id, name: r.rawAddress }))),
        availabilitySlotId: options(slots.map(r => ({
            id: r.id, name: date(r.startDatetime) + ' — ' + date(r.endDatetime)
        })))
    }, 'Confirmar pedido'))
}
