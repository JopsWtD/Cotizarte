import { session, isAdmin } from './api.js'
import { el, link, button } from './ui.js'
import { login, logout, profile } from './auth.js'
import { cart, basket } from './cart.js'
import { market } from './marketplace.js'
import { addresses, orders } from './customer.js'
import { admin } from './admin.js'

function navigation() {
    const nav = document.querySelector('header nav')
    nav.replaceChildren(link('market', 'CotizArte'))
    if (isAdmin()) nav.append(link('admin', 'Administrar'))
    else {
        nav.append(link('cart', 'Carrito (' + cart().reduce((sum, item) => sum + item.quantity, 0) + ')'))
        if (session()) nav.append(link('addresses', 'Direcciones'), link('orders', 'Pedidos'))
    }
    if (session()) nav.append(link('profile', 'Perfil'), button('Salir', logout))
    else nav.append(link('login', 'Ingresar o registrarme'))
}

async function render() {
    navigation()
    const view = el('section')
    document.querySelector('main').replaceChildren(view)
    window.scrollTo(0, 0)
    const route = location.hash.slice(1).split('/')
    const [page, id, , child] = route
    const user = session()?.user
    try {
        if ([id, child].some(value => value != null && !/^\d+$/.test(value))) throw Error('Ruta inválida')
        if (['admin', 'addresses', 'orders', 'login', 'profile'].includes(page) && !user)
            return login(view)
        if ((page === 'admin' && !isAdmin()) || (['cart', 'orders', 'addresses'].includes(page) && isAdmin()))
            throw Error('Tu cuenta no tiene acceso a esta sección.')
        switch (page) {
            case 'admin': await admin(view, route); break
            case 'login':
            case 'profile': await profile(view); break
            case 'addresses': addresses(view); break
            case 'orders': await orders(view, id); break
            case 'cart': await basket(view); break
            default: await market(view, route)
        }
    } catch (error) {
        view.append(el('p', error.message))
    }
}

window.addEventListener('hashchange', render)
window.addEventListener('cart', navigation)
window.addEventListener('expired', () => {
    sessionStorage.setItem('expired', 'true')
    logout()
})
render()
