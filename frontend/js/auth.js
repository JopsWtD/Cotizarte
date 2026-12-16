import { api, session, isAdmin } from './api.js'
import { el, select } from './ui.js'
import { form } from './forms.js'
import { cart } from './cart.js'

const personal = 'firstName middleName? surname secondSurname? phone email'

export function logout() {
    sessionStorage.removeItem('session')
    sessionStorage.removeItem('cart')
    if (location.hash === '#login') location.reload()
    else location.hash = 'login'
}

export function login(parent) {
    const type = select('Tipo de acceso', [
        ['', 'Ya tengo cuenta'], ['customers', 'Registro de cliente'],
        ['bakery-admins', 'Registro de administrador']
    ])
    const title = el('h1')
    const panel = el('section')
    if (sessionStorage.getItem('expired')) {
        parent.append(el('p', 'Tu sesión expiró. Vuelve a iniciar sesión.'))
        sessionStorage.removeItem('expired')
    }
    parent.append(title, type, panel)
    function show() {
        const role = type.value
        title.textContent = role ? 'Crear cuenta' : 'Iniciar sesión'
        panel.replaceChildren(form((role ? personal : 'email') + ' password', async body => {
            if (role) await api(role, 'POST', body)
            const auth = await api('auth/login', 'POST', { email: body.email, password: body.password })
            sessionStorage.setItem('session', JSON.stringify(auth))
            const destination = isAdmin() ? 'admin' : cart().length ? 'cart' : 'market'
            if (location.hash === '#' + destination) location.reload()
            else location.hash = destination
        }, {}, {}, role ? 'Registrarme' : 'Entrar'))
    }
    type.addEventListener('change', show)
    show()
}

export async function profile(parent) {
    const user = await api('users/me')
    parent.append(el('h1', 'Mi perfil'), form(personal, async body => {
        await api('users/me', 'PUT', body)
        const auth = session()
        Object.assign(auth.user, body)
        sessionStorage.setItem('session', JSON.stringify(auth))
        alert('Perfil actualizado')
    }, user), el('h2', 'Cambiar contraseña'), form('currentPassword newPassword', async body => {
        await api('users/me/password', 'PATCH', body)
        logout()
    }))
}
